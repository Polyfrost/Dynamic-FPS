package net.lostluma.dynamic_fps.impl.fabric.service

import java.nio.file.Path

interface Platform {
    val cacheDir: Path
    val configDir: Path
    val isDevelopmentEnvironment: Boolean

    fun registerStartTickEvent(event: Runnable)
}
