import java.io.ByteArrayOutputStream
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    checkstyle
    pmd
    jacoco
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spotbugs)
    alias(libs.plugins.jig)
    alias(libs.plugins.sonarqube)
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

// デモ環境のイメージだけに足す依存。本番の jar には入れない（ADR-009）。
val demoOnly: Configuration by configurations.creating

// 移行用タスクだけに足す依存。同じイメージの別の場所に置き、アプリケーションは読み込まない（インフラ設計 10.4）。
val migrationOnly: Configuration by configurations.creating

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.thymeleaf)
    // ドメインの型の役割と、層の輪を表す注釈。
    implementation(libs.jmolecules.ddd)
    implementation(libs.jmolecules.onion)
    implementation(libs.mybatis.spring.boot.starter)
    runtimeOnly(libs.postgresql)
    // 移行用タスクの組み立てにだけ使う。本番の jar には入れない。
    compileOnly(libs.flyway.core)
    compileOnly(libs.postgresql)
    migrationOnly(platform(SpringBootPlugin.BOM_COORDINATES))
    migrationOnly(libs.flyway.core)
    migrationOnly(libs.flyway.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.security.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(platform(libs.cucumber.bom))
    testImplementation(libs.cucumber.java)
    testImplementation(libs.cucumber.spring)
    testImplementation(libs.cucumber.junit.platform.engine)
    testImplementation(libs.junit.platform.suite)
    testImplementation(libs.playwright)
    // 移行は、アプリケーションとは別のタスクが行う。本番の jar に Flyway を入れない。
    testImplementation(libs.flyway.core)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit5)
    testImplementation(libs.jmolecules.archunit)
    testRuntimeOnly(libs.flyway.postgresql)

    demoOnly(platform(SpringBootPlugin.BOM_COORDINATES))
    demoOnly(libs.spring.boot.starter.flyway)
    demoOnly(libs.flyway.postgresql)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// CI の脆弱性の検査が、実行時の依存の一覧（gradle.lockfile）を出力する。リポジトリには置かない。
configurations.runtimeClasspath {
    resolutionStrategy.activateDependencyLocking()
}

// jar に入らない依存を、イメージに足す分だけ写す。デモ環境では起動のときに移行も行い、本番では移行用タスクだけが使う。
fun copyExtraLibs(name: String, extra: Configuration, directory: String) = tasks.register<Sync>(name) {
    group = "build"
    description = "イメージの $directory に足す依存を写す"
    val production = configurations.named("productionRuntimeClasspath")
    from(extra)
    exclude { element -> production.get().files.any { it.name == element.name } }
    into(layout.buildDirectory.dir(directory))
}
copyExtraLibs("copyDemoLibs", demoOnly, "demo-lib")
copyExtraLibs("copyMigrationLibs", migrationOnly, "migration-lib")

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing", "-Werror"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// アーキテクチャテストの見本は、違反をわざと含むため、静的解析の対象にしない。
val samples = "**/architecture/sample/**"

checkstyle {
    toolVersion = libs.versions.checkstyle.get()
    maxWarnings = 0
}

tasks.withType<Checkstyle>().configureEach {
    exclude(samples)
}

pmd {
    toolVersion = libs.versions.pmd.get()
    ruleSets = emptyList()
    // 本体には、オブジェクト指向開発ガイドのルール（ruleset-oo.xml）も適用する。テストは pmdTest で別に指定する。
    ruleSetFiles = files("config/pmd/ruleset.xml", "config/pmd/ruleset-oo.xml")
    isConsoleOutput = true
}

// PMD が JDK の型を解決できるように、実行環境のクラス一覧を補助クラスパスに足す。
val jrtFs = javaToolchains.launcherFor(java.toolchain).map { it.metadata.installationPath.file("lib/jrt-fs.jar") }

tasks.withType<Pmd>().configureEach {
    exclude(samples)
    classpath = files(classpath, jrtFs)
}

tasks.named<Pmd>("pmdTest") {
    ruleSetFiles = files("config/pmd/ruleset-test.xml")
}

spotbugs {
    toolVersion = libs.versions.spotbugs.asProvider().get()
    excludeFilter = file("config/spotbugs/exclude.xml")
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

// ブラウザを使う検証は e2eTest で行う。
// 未完成の受け入れシナリオには @wip を付け、junit-platform.properties で check と CI から除く。
tasks.test {
    useJUnitPlatform { excludeTags("e2e", "manual", "performance") }
    finalizedBy(tasks.jacocoTestReport)
}

tasks.register<Test>("acceptanceWip") {
    group = "verification"
    description = "未完成（@wip）の受け入れシナリオだけを実行する。失敗する間は、次に作るものを示す"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    include("**/AcceptanceTest.class")
    systemProperty("cucumber.filter.tags", "@wip")
}

tasks.register<Test>("e2eTest") {
    group = "verification"
    description = "ブラウザで画面を操作して検証する（Docker が必要。最初に installBrowsers を実行する）"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("e2e")
        // 受け入れテストのスイートは test で実行する。空のスイートは失敗になるため除く。
        excludeEngines("junit-platform-suite")
    }
    // 既定では、使わないブラウザまで自動で取得する。取得は installBrowsers に限る。
    environment("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")
    shouldRunAfter(tasks.test)
}

// 5 年分のデータ量で画面の応答時間を測る（NFR-P）。時間がかかるので、必要なときに動かす。
tasks.register<Test>("performanceTest") {
    group = "verification"
    description = "5 年分のデータ量で、画面の応答時間が目標に収まることを確かめる"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        includeTags("performance")
        excludeEngines("junit-platform-suite")
    }
    testLogging.showStandardStreams = true
}

// 操作マニュアルの画像を、デモ環境を撮って作り直す。接続先は -PmanualUrl で変えられる。
tasks.register<Test>("manualScreenshots") {
    group = "documentation"
    description = "操作マニュアル（docs/manual）の画面の画像を撮り直す"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("manual")
        excludeEngines("junit-platform-suite")
    }
    environment("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")
    systemProperty("manual.url", providers.gradleProperty("manualUrl")
        .getOrElse("https://c-production-management-demo-5395fba0ae0c.herokuapp.com"))
    systemProperty("manual.dir", rootDir.resolve("../../docs/manual/assets").canonicalPath)
    outputs.upToDateWhen { false }
}

// ブラウザの取得。Linux の CI では -PwithDeps を付けて、OS のライブラリも入れる。
tasks.register<JavaExec>("installBrowsers") {
    group = "verification"
    description = "Playwright のブラウザ（Chromium）を取得する"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.microsoft.playwright.CLI"
    args = listOfNotNull("install", "--with-deps".takeIf { project.hasProperty("withDeps") }, "chromium")
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    // SonarQube がカバレッジを読む。
    reports.xml.required = true
}

// 手元の SonarQube で解析する（開発戦略）。接続先とトークンは、環境変数 SONAR_HOST_URL と SONAR_TOKEN で渡す。
sonar {
    properties {
        property("sonar.projectKey", "production-management")
        property("sonar.projectName", "生産管理システム")
        property("sonar.exclusions", samples)
        property("sonar.test.exclusions", samples)
        // Quality Gate の結果を待ち、不合格ならタスクを失敗にする。
        property("sonar.qualitygate.wait", true)
        // 命名は日本語のため。import の順は Checkstyle に合わせる。空のパッケージは設計の枠として置いている。
        val ignored = mapOf(
            "classes" to "java:S101",
            "methods" to "java:S100",
            "fields" to "java:S116",
            "locals" to "java:S117",
            "packages" to "java:S120",
            "testClasses" to "java:S3577",
            "interfaces" to "java:S114",
            "constants" to "java:S115",
            "imports" to "java:S8445",
            "emptyPackages" to "java:S4032",
        )
        property("sonar.issue.ignore.multicriteria", ignored.keys.joinToString(","))
        ignored.forEach { (key, rule) ->
            property("sonar.issue.ignore.multicriteria.$key.ruleKey", rule)
            property("sonar.issue.ignore.multicriteria.$key.resourceKey", "**/*.java")
        }
    }
}

tasks.named("sonar") {
    dependsOn(tasks.testClasses, tasks.jacocoTestReport)
}

// 設計文書をコードから生成する（docs/reference/JIG導入ガイド.md）。
// このプロジェクトのドメインは <コンテキスト>.domain と共有カーネルなので、JIG の既定から変える。
jig {
    modelPattern = ".+\\.(domain|shared)\\..+"
}

// ER 図と表定義を、使い捨ての DB から生成する（docs/reference/SchemaSpy導入ガイド.md）。
val schemaSpyOutput = layout.buildDirectory.dir("schemaspy")

fun schemaSpyCompose(vararg args: String) =
    listOf("docker", "compose", "-f", "docker-compose.schemaspy.yml") + args

val schemaSpyDown = tasks.register<Exec>("schemaSpyDown") {
    group = "documentation"
    description = "SchemaSpy の使い捨ての DB を片付ける"
    commandLine(schemaSpyCompose("down", "--volumes", "--remove-orphans"))
}

val schemaSpyMigrate = tasks.register<Exec>("schemaSpyMigrate") {
    group = "documentation"
    description = "使い捨ての DB にマイグレーションを当てる"
    val output = schemaSpyOutput
    doFirst {
        delete(output)
        output.get().asFile.mkdirs()
    }
    commandLine(schemaSpyCompose("run", "--rm", "flyway"))
    finalizedBy(schemaSpyDown)
}

// 表が 1 つもないと、エラーにならずに空の図ができる。
val schemaSpyCheck = tasks.register<Exec>("schemaSpyCheck") {
    group = "documentation"
    description = "表が作られたことを確かめる"
    dependsOn(schemaSpyMigrate)
    val result = ByteArrayOutputStream()
    standardOutput = result
    commandLine(
        schemaSpyCompose(
            "exec", "-T", "postgres", "psql", "-U", "prodmgmt_owner", "-d", "prodmgmt", "-tAc",
            "SELECT count(*) FROM information_schema.tables " +
                "WHERE table_schema = 'public' AND table_name <> 'flyway_schema_history'",
        ),
    )
    doLast {
        check(result.toString().trim().toInt() > 0) { "表がありません。マイグレーションの置き場所を確認してください。" }
    }
    finalizedBy(schemaSpyDown)
}

tasks.register<Exec>("schemaSpy") {
    group = "documentation"
    description = "使い捨ての DB にマイグレーションを当てて ER 図を生成する"
    dependsOn(schemaSpyCheck)
    commandLine(schemaSpyCompose("run", "--rm", "schemaspy"))
    finalizedBy(schemaSpyDown)
}
