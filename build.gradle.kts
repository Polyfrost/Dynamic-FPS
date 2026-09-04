plugins {
    id("net.fabricmc.fabric-loom-remap") version("1.17.+")
    id("ploceus") version("1.17.+")
}

group = "net.lostluma"
version = "mod_version"()

ploceus {
    setIntermediaryGeneration(2)
}

repositories {
    exclusiveContent {
        forRepository {
            maven {
                name = "LostLuma"
                url = uri("https://maven.lostluma.net/releases")
            }
        }
        filter {
            includeGroup("net.lostluma")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${"minecraft_version"()}")
    mappings(loom.layered {
        mappings(ploceus.featherMappings("feather_version"()))
        mappings(rootProject.file("gradle/feather-overrides.tiny"))
    })

    modImplementation("net.fabricmc:fabric-loader:${"fabric_version"()}")
    ploceus.dependOsl("osl_version"())

    implementation("net.lostluma:battery:${"battery_version"()}")
    include("net.lostluma:battery:${"battery_version"()}")
}

tasks.processResources {
    val v = project.version
    inputs.property("version", v)

    filesMatching("fabric.mod.json") {
        expand("version" to v)
    }
}

operator fun String.invoke() = rootProject.providers.gradleProperty(this).orNull
    ?: error("Property $this not found")