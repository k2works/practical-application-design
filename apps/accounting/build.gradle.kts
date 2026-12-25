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
    implementation(libs.mybatis.spring.boot.starter)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.archunit.junit5)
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

// test は Java だけで動く。PostgreSQL に固有の検証（権限、制約）は、Docker を使う postgresTest で行う。
tasks.test {
    useJUnitPlatform { excludeTags("postgres") }
}

val postgresTest = tasks.register<Test>("postgresTest") {
    group = "verification"
    description = "PostgreSQL のコンテナで、DB に固有の振る舞いを検証する（Docker が必要）"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags("postgres") }
    shouldRunAfter(tasks.test)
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

// 変異テストはドメインだけを対象にする。時間がかかるため check には含めない。
pitest {
    pitestVersion = libs.versions.pitest.asProvider().get()
    junit5PluginVersion = libs.versions.pitest.junit5.get()
    targetClasses = listOf("com.example.accounting.*.domain.*", "com.example.accounting.shared.*")
    targetTests = listOf("com.example.accounting.*")
    failWhenNoMutations = false
    excludedGroups = listOf("postgres")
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
