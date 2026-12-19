// Shared setup only. Each module (core, cli) applies the plugins it needs in its own build file.
plugins {
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.serialization") version "2.4.21" apply false
}

allprojects {
    // group + version let other builds (e.g. a GUI using includeBuild) find core as com.robert:core
    group = "com.robert"
    version = "1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}
