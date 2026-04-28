import org.gradle.api.tasks.JavaExec

plugins {
    kotlin("jvm") version "2.2.10"
    application
}

group = "ai.vipt"
version = "0.1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("ai.koog:koog-agents:0.6.2")
    implementation("ai.koog:agents-features-event-handler:0.6.2")  // For handleEvents (streaming, tool progress)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("org.yaml:snakeyaml:2.2")
    runtimeOnly("org.slf4j:slf4j-nop:2.0.16")  // Suppress "No SLF4J providers" warning
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("ai.vipt.MainKt")
}

// Ensure stdin is passed through for interactive REPL
tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
}
