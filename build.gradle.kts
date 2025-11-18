plugins {
    kotlin("jvm") version "2.1.21"
    application
    id("org.jlleitschuh.gradle.ktlint") version "11.6.1"
}

group = "ru.yarsu"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass = "ru.yarsu.MainKt"
}

tasks.withType<JavaExec> {
    standardInput = System.`in`
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.2")
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(17)
}

ktlint {
    version.set("0.50.0")
    verbose.set(true)
    outputToConsole.set(true)
}
