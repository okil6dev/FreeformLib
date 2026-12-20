pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        mapBuilds { _, node -> "build.${node.project.substringAfterLast('-')}.gradle.kts" }
        versions(
            "1.21.1-fabric" to "1.21.1",
            "1.21.1-neoforge" to "1.21.1",
            "1.21.2-fabric" to "1.21.2",
            "1.21.2-neoforge" to "1.21.2",
            "1.21.3-fabric" to "1.21.3",
            "1.21.3-neoforge" to "1.21.3",
            "1.21.4-fabric" to "1.21.4",
            "1.21.4-neoforge" to "1.21.4",
            "1.21.5-fabric" to "1.21.5",
            "1.21.5-neoforge" to "1.21.5",
            "1.21.6-fabric" to "1.21.6",
            "1.21.6-neoforge" to "1.21.6",
            "1.21.7-fabric" to "1.21.7",
            "1.21.7-neoforge" to "1.21.7",
            "1.21.8-fabric" to "1.21.8",
            "1.21.8-neoforge" to "1.21.8",
            "1.21.9-fabric" to "1.21.9",
            "1.21.9-neoforge" to "1.21.9",
            "1.21.10-fabric" to "1.21.10",
            "1.21.10-neoforge" to "1.21.10"
        )
        vcsVersion = "1.21.1-neoforge"
    }
}

rootProject.name = "FreeformLib"
