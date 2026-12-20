plugins {
    id("fabric-loom") version "1.20.2"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}-fabric"
base.archivesName = sc.properties["mod.id"]

val requiredJava = JavaVersion.VERSION_21

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
}

loom {
    runConfigs.all {
        runDir = "../../run/"
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("id", sc.properties["mod.id"])
            register("name", sc.properties["mod.name"])
            register("description", sc.properties["mod.description"])
            register("version", sc.properties["mod.version"])
            register("authors", sc.properties["mod.authors"])
            register("license", sc.properties["mod.license"])
            register("minecraft", sc.properties["mod.mc_compat"])
        }

        filesMatching("fabric.mod.json") { expand(props) }
        exclude("META-INF/neoforge.mods.toml")
    }

    named<Jar>("sourcesJar") {
        exclude("META-INF/neoforge.mods.toml")
    }

    // Includes the license file in the built mod.
    withType<Jar> {
        val name = sc.properties["mod.id"]
        inputs.property("mod_id", name)
        from("../../LICENSE") { rename { "$it-$name" } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", sc.properties["mod.version"])
        from(named<Task>("remapJar"), named<Task>("remapSourcesJar"))
        into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
    }
}
