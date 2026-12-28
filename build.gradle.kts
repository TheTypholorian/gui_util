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
    implementation(project(":rendering_util"))
    //implementation("net.java.dev.jna:jna:5.19.1")
    //implementation("net.java.dev.jna:jna-platform:5.19.1")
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