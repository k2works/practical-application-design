import java.io.ByteArrayOutputStream
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    checkstyle
    pmd
    jacoco
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spotbugs)
    alias(libs.plugins.pitest)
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

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.mybatis.spring.boot.starter)
    implementation(libs.spring.security.crypto)
    implementation(libs.jmolecules.ddd)
    implementation(libs.jmolecules.onion)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.thymeleaf)
    runtimeOnly(libs.postgresql)

    // Spring Boot が選ぶ Tomcat 11.0.27 に、重大な脆弱性（GHSA-hjgg-fgrg-v37h）がある。修正版まで上げる。Spring Boot の更新で追い付いたら外す。
    val tomcatFixed = "11.0.29"
    constraints {
        implementation("org.apache.tomcat.embed:tomcat-embed-core:$tomcatFixed") { because("GHSA-hjgg-fgrg-v37h") }
        implementation("org.apache.tomcat.embed:tomcat-embed-el:$tomcatFixed")
        implementation("org.apache.tomcat.embed:tomcat-embed-websocket:$tomcatFixed")
    }

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.security.test)
    testImplementation(libs.archunit.junit5)
    testImplementation(libs.jmolecules.archunit)
    testImplementation(platform(libs.cucumber.bom))
    testImplementation(libs.cucumber.java)
    testImplementation(libs.cucumber.spring)
    testImplementation(libs.cucumber.junit.platform.engine)
    testImplementation(libs.junit.platform.suite)
    testImplementation(libs.playwright)
    testImplementation(libs.flyway.core)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.postgresql)
    testRuntimeOnly(libs.flyway.postgresql)
    testRuntimeOnly(libs.junit.platform.launcher)
    // 開発環境と受け入れテストは H2 で動かす。本番の成果物には、H2 も Flyway の自動実行も入れない（ADR-009）。
    testAndDevelopmentOnly(platform(SpringBootPlugin.BOM_COORDINATES))
    testAndDevelopmentOnly(libs.h2)
    testAndDevelopmentOnly(libs.spring.boot.flyway)
    testAndDevelopmentOnly(libs.flyway.core)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing", "-Werror"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// test は Java だけで動く。PostgreSQL に固有の検証（権限、制約）は Docker を使う postgresTest、
// ブラウザを使う検証は e2eTest で行う。
// 受け入れシナリオは画面を Chromium で操作する。手元では最初に 1 回 installBrowsers を実行する。
// 未完成の受け入れシナリオには @wip を付け、junit-platform.properties で check と CI から除く。
tasks.test {
    useJUnitPlatform { excludeTags("postgres", "e2e", "performance", "manual", "wip") }
}

// 先に書いた性質テストは @Tag("wip") で check から除き、実装する Bolt で外す。
tasks.register<Test>("unitWip") {
    group = "verification"
    description = "未完成（wip）の性質テストだけを実行する"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags("wip") }
    exclude("**/AcceptanceTest.class")
}

tasks.register<Test>("acceptanceWip") {
    group = "verification"
    description = "未完成（@wip）の受け入れシナリオだけを実行する。失敗する間は、次に作るものを示す"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    include("**/AcceptanceTest.class")
    systemProperty("cucumber.filter.tags", "@wip")
}

val postgresTest = tasks.register<Test>("postgresTest") {
    group = "verification"
    description = "PostgreSQL のコンテナで、DB に固有の振る舞いを検証する（Docker が必要）"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("postgres")
        // 受け入れテストのスイートは test で実行する。空のスイートは失敗になるため除く。
        excludeEngines("junit-platform-suite")
    }
    // 起動した構成ごとに接続のプールが残るので、DB の接続の上限を超えないように小さくする。
    systemProperty("spring.datasource.hikari.maximum-pool-size", "4")
    shouldRunAfter(tasks.test)
}

// 5 年分のデータを作って応答時間を測る。時間がかかるので check には入れない。
tasks.register<Test>("performanceTest") {
    group = "verification"
    description = "PostgreSQL に 5 年分のデータを作り、性能の基準を確かめる（Docker が必要）"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("performance")
        excludeEngines("junit-platform-suite")
    }
}

// ユーザーマニュアルの画面を撮り直す。UI を変えたら実行する。
tasks.register<Test>("manualScreenshots") {
    group = "documentation"
    description = "ユーザーマニュアルの画面を docs/manual/assets に撮る"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("manual")
        excludeEngines("junit-platform-suite")
    }
    systemProperty("manual.assets", rootDir.resolve("../../docs/manual/assets").path)
    outputs.upToDateWhen { false }
}

val e2eTest = tasks.register<Test>("e2eTest") {
    group = "verification"
    description = "ブラウザで画面を操作して検証する（H2 を使う。Docker は不要）"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("e2e")
        excludeEngines("junit-platform-suite")
    }
    // 起動した構成ごとに接続のプールが残るので、DB の接続の上限を超えないように小さくする。
    systemProperty("spring.datasource.hikari.maximum-pool-size", "4")
    shouldRunAfter(tasks.test)
}

// ブラウザの取得。Linux の CI では -PwithDeps を付けて、OS のライブラリも入れる。
tasks.register<JavaExec>("installBrowsers") {
    group = "verification"
    description = "Playwright のブラウザ（Chromium、WebKit）を取得する"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.microsoft.playwright.CLI"
    args = listOfNotNull("install", "--with-deps".takeIf { project.hasProperty("withDeps") }, "chromium", "webkit")
}

// デモ環境のイメージだけに足す依存（H2 と Flyway）を写す。本番の成果物には入れない（ADR-011）。
tasks.register<Sync>("copyDemoLibs") {
    group = "build"
    description = "デモ環境のイメージに足す依存を写す"
    val production = configurations.named("productionRuntimeClasspath")
    from(configurations.testAndDevelopmentOnly)
    exclude { element -> production.get().files.any { it.name == element.name } }
    into(layout.buildDirectory.dir("demo-lib"))
}

tasks.bootRun {
    systemProperty("spring.profiles.default", "dev")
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

// CI の脆弱性の検査は、実行時の依存の一覧（--write-locks で出力する）を使う。
configurations.runtimeClasspath {
    resolutionStrategy.activateDependencyLocking()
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

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    // SonarQube がカバレッジを読む（Bolt 1-3）。
    reports.xml.required = true
}

// 手元の SonarQube で解析する（開発戦略）。接続先とトークンは、環境変数 SONAR_HOST_URL と SONAR_TOKEN で渡す。
sonar {
    properties {
        property("sonar.projectKey", "accounting")
        property("sonar.projectName", "D 社 会計システム")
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

// 変異テストはドメインだけを対象にする。時間がかかるため check には含めない。
pitest {
    pitestVersion = libs.versions.pitest.asProvider().get()
    junit5PluginVersion = libs.versions.pitest.junit5.get()
    targetClasses = listOf("com.example.accounting.*.domain.*", "com.example.accounting.shared.*")
    // ドメインのテストだけで検査する。画面や Spring を起動するテストを含めると、終わるまでに時間がかかりすぎる。
    targetTests = listOf("com.example.accounting.*.domain.*", "com.example.accounting.shared.*")
    threads = 4
    failWhenNoMutations = false
    excludedGroups = listOf("postgres", "e2e", "wip")
    timestampedReports = false
}

// 設計ドキュメントをコードから生成する（docs/reference/JIG導入ガイド.md）。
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
            "exec", "-T", "postgres", "psql", "-U", "accounting_owner", "-d", "accounting", "-tAc",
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
