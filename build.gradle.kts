plugins {
    kotlin("jvm") version "2.4.21"
}

group = "net.typho"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://typho.net/maven")
}

dependencies {
    api("net.typho:rendering_util:1.0.0")
}

kotlin {
    jvmToolchain(21)
}

tasks.register<Exec>("runRenderDoc") {
    group = "application"

    dependsOn("testClasses")

    val renderDoc = "C:/Program Files/RenderDoc/renderdoccmd.exe"
    val testClass = "TestKt"

    val testClasspath = sourceSets["test"].runtimeClasspath
    val javaPath = javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    }

    commandLine(
        renderDoc,
        "capture",
        "--wait-for-exit",
        "--working-dir",
        project.projectDir.absolutePath,
        javaPath.get().executablePath.asFile.absolutePath,
        "-cp",
        testClasspath.asPath,
        testClass
    )
}