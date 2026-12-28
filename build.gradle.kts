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

    // OneConfig is optional and only loads its entrypoint when it is installed
    compileOnly("org.polyfrost.oneconfig:config:${polyfrost.prop("deps.oneconfig")}") { isTransitive = false }
    compileOnly("org.polyfrost.oneconfig:config-impl:${polyfrost.prop("deps.oneconfig")}") { isTransitive = false }
}
