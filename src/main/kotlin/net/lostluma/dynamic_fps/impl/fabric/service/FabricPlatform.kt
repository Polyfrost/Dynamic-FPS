package net.lostluma.dynamic_fps.impl.fabric.service

import java.nio.file.Files
import java.nio.file.Path
import net.fabricmc.loader.api.FabricLoader
import net.lostluma.dynamic_fps.impl.fabric.Constants
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents

class FabricPlatform : Platform {
    override val cacheDir: Path
        get() = Files.createDirectories(FabricLoader.getInstance().gameDir.resolve(".cache").resolve(Constants.MOD_ID))

    override val configDir: Path
        get() = FabricLoader.getInstance().configDir

    override val isDevelopmentEnvironment: Boolean
        get() = FabricLoader.getInstance().isDevelopmentEnvironment

    override fun registerStartTickEvent(event: Runnable) {
        MinecraftClientEvents.TICK_START.register { event.run() }
    }
}
