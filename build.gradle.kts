import com.github.spotbugs.snom.Confidence

plugins {
    java
    application
    checkstyle
    pmd
    jacoco
    alias(libs.plugins.spotbugs)
}

group = "org.nxckywhxte"
version = "0.1.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

dependencies {
    implementation(libs.flatlaf)
    implementation(libs.flatlaf.extras)

    implementation(libs.sqlite.jdbc)
    implementation(libs.jackson.databind)

    implementation(libs.slf4j.api)
    runtimeOnly(libs.logback.classic)

    implementation(libs.spotbugs.annotations)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.assertj.core)
    testImplementation(libs.mockito.core)

    testRuntimeOnly(libs.junit.platform.launcher)
}

application {
    mainClass.set("org.nxckywhxte.bdo.nickname.generator.App")
    applicationDefaultJvmArgs = listOf("-Dfile.encoding=UTF-8","--enable-native-access=ALL-UNNAMED")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
    options.compilerArgs.addAll(
        listOf(
            "-Xlint:all",
            "-Werror",
            "-parameters"
        )
    )
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("file.encoding", "UTF-8")
    jvmArgs("-Dfile.encoding=UTF-8", "--enable-native-access=ALL-UNNAMED")

    testLogging {
        events("passed", "skipped", "failed")
    }
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

checkstyle {
    toolVersion = libs.versions.checkstyle.get()
    configFile = rootProject.file("config/checkstyle/checkstyle.xml")
    maxWarnings = 0
    isIgnoreFailures = false
}

pmd {
    toolVersion = libs.versions.pmd.get()
    ruleSets = listOf<String>()
    ruleSetFiles = files("config/pmd/pmd-ruleset.xml")
    isIgnoreFailures = false
    isConsoleOutput = true
}

spotbugs {
    toolVersion.set(libs.versions.spotbugsTool.get())
    ignoreFailures.set(false)
    effort.set(com.github.spotbugs.snom.Effort.MAX)
    excludeFilter.set(file("config/spotbugs/exclude.xml"))
    reportLevel = Confidence.LOW
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)

    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestReport)
}

tasks.register("quality") {
    group = "verification"
    description = "Runs all tests and static analysis checks."
    dependsOn(tasks.check)
}

tasks.wrapper {
    gradleVersion = "9.7.0"
    distributionType = Wrapper.DistributionType.ALL
}
