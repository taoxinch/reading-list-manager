plugins {
    kotlin("jvm") version "2.3.21"
    application
}

group = "com.taoxinch"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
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
