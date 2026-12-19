// The shared library: DMA, DML, file parsing and unzipping. No main(), no CLI or GUI code.
plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
    `java-library`
}

val ktorVersion = "3.6.2"

dependencies {
    // `api`: these types appear in core's public API (constructors, return types),
    // so anything using core needs them too.
    api("io.ktor:ktor-client-core:$ktorVersion")                   // DMA(httpClient: HttpClient)
    api("io.ktor:ktor-client-content-negotiation:$ktorVersion")    // DMA needs a client with JSON negotiation installed
    api("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0") // @Serializable API types
    api("com.akuleshov7:ktoml-core:0.7.1")                          // DML(tomlReader: Toml)

    // `implementation`: only used inside core
    implementation("org.apache.commons:commons-compress:1.28.0")
    implementation("org.tukaani:xz:1.13")
    constraints {
        implementation("commons-codec:commons-codec:1.23.0") {
            because("CVE-2026-119078; commons-compress 1.28.0 pulls in 1.19.0")
        }
    }

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}
