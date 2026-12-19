// The command-line app, built on core.
plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
    application
}

dependencies {
    implementation(project(":core"))
    implementation("io.ktor:ktor-client-cio:3.6.2")      // the HTTP engine is the app's choice, not core's
    implementation("com.github.ajalt.clikt:clikt:5.2.1")

    testImplementation(kotlin("test"))
}

application {
    mainClass.set("com.robert.MainKt")
    applicationName = "divacmd"   // → bin/divacmd.bat from installDist
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}

// Run from the repo root so dev downloads keep landing in DivaCMD/downloads/
// (Gradle would otherwise use cli/ as the working directory).
tasks.named<JavaExec>("run") {
    workingDir = rootDir
}
