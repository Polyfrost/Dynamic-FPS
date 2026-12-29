plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    publishing {
        displayName = "Legacy {name} {version}"
    }
}

repositories {
    exclusiveContent {
        forRepository { maven("https://maven.lostluma.net/releases") { name = "LostLuma" } }
        filter { includeGroup("net.lostluma") }
    }
}

dependencies {
    implementation("net.lostluma:battery:${polyfrost.prop("deps.battery")}")
    include("net.lostluma:battery:${polyfrost.prop("deps.battery")}")

    modCompileOnly("maven.modrinth:argentum:${polyfrost.prop("deps.argentum")}") { isTransitive = false }
}
