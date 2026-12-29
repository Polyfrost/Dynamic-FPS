package net.lostluma.dynamic_fps.impl.fabric.service

interface ModCompat {
    val isDisabled: Boolean

    val disableOverlayOptimization: Boolean

    /**
     * Make other mods draw the next frame to the main framebuffer rather than to the window directly.
     */
    fun requestFramebuffer()
}
