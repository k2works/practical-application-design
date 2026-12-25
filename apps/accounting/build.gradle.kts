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

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.archunit.junit5)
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
    timestampedReports = false
}

// 設計ドキュメントをコードから生成する（docs/reference/JIG導入ガイド.md）。
// このプロジェクトのドメインは <コンテキスト>.domain と共有カーネルなので、JIG の既定から変える。
jig {
    modelPattern = ".+\\.(domain|shared)\\..+"
}
