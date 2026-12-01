plugins {
    kotlin("jvm") version "2.3.21"
    kotlin("plugin.serialization") version "2.3.21"
    application
    id("org.jetbrains.kotlinx.kover") version "0.9.11"
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
}

group = "com.taoxinch"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    implementation("com.github.ajalt.clikt:clikt:4.4.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.14.5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.14.5")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("com.taoxinch.readinglist.MainKt")
}

tasks.test {
    useJUnitPlatform()
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
}

tasks.named("check") {
    dependsOn("koverHtmlReport")
}
