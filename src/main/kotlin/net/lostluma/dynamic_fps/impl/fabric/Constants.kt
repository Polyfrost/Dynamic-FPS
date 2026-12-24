package net.lostluma.dynamic_fps.impl.fabric

import net.lostluma.dynamic_fps.impl.fabric.service.Services

object Constants {
    const val MOD_ID = "dynamic_fps"
    val DEBUG = Services.PLATFORM.isDevelopmentEnvironment

    /**
     * Lowest limit the game loop runs at. Frames are canceled to go below it.
     */
    const val MIN_FRAME_RATE_LIMIT = 15

    /**
     * Minecraft considers limits >= 260 as unlimited.
     */
    const val NO_FRAME_RATE_LIMIT = 260

    /**
     * Default frame rate limit on all title screens.
     */
    const val TITLE_FRAME_RATE_LIMIT = 60
}
