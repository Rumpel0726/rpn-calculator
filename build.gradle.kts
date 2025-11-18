plugins {
    kotlin("jvm") version "2.1.21"
    application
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
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(17)
}