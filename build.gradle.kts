plugins {
    kotlin("jvm") version "2.4.21"
}

group = "com.robert"
version = "1.0-SNAPSHOT"
val ktorVersion = "3.6.2"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("io.ktor:ktor-client-core:${ktorVersion}")
    implementation("io.ktor:ktor-client-cio:${ktorVersion}")
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}