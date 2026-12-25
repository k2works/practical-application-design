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

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation(libs.spring.boot.starter)
    // ドメインの型の役割と、層の輪を表す注釈。
    implementation(libs.jmolecules.ddd)
    implementation(libs.jmolecules.onion)
    implementation(libs.mybatis.spring.boot.starter)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    // 移行は、アプリケーションとは別のタスクが行う。本番の jar に Flyway を入れない。
    testImplementation(libs.flyway.core)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit5)
    testImplementation(libs.jmolecules.archunit)
    testRuntimeOnly(libs.flyway.postgresql)
    testRuntimeOnly(libs.junit.platform.launcher)
}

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

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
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
