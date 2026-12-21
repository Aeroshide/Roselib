pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/releases/") { name = "KikuGie Releases" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.8"
    id("dev.kikugie.loom-back-compat") version "0.4.2"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        versions(
            "26.4.1",
            "26.3",
            "26.2",
            "26.1.2",
            "1.21.11",
            "1.21.10",
            "1.21.8",
            "1.21.5",
            "1.21.4",
            "1.21.3",
            "1.20.6",
            "1.20.4",
            "1.20.2",
            "1.20.1",
            "1.19.4",
            "1.19.2",
            "1.17.1",
            "1.16.5",
            "1.16.1",
            "1.15.2",
            "1.14.4",
        )
    }
}

rootProject.name = "Rose-Bush"
