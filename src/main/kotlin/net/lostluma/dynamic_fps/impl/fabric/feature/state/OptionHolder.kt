package net.lostluma.dynamic_fps.impl.fabric.feature.state

import net.lostluma.dynamic_fps.impl.fabric.config.option.GraphicsState
import net.minecraft.client.Options

/**
 * Helper for saving, overriding, and re-applying vanilla options.
 *
 * Different power states may be configured to use different graphics settings.
 */
object OptionHolder {
    private var cloudRenderMode = 0
    private var ambientOcclusion = 0
    private var particles = 0
    private var entityShadows = false
    private var fancyGraphics = false

    /**
     * Create an in-memory copy of current vanilla graphics options.
     *
     * This MUST be called while graphics options have not been changed yet.
     */
    fun copyOptions(options: Options) {
        cloudRenderMode = options.cloudRenderMode
        ambientOcclusion = options.ambientOcclusion
        particles = options.particles
        entityShadows = options.entityShadows
        fancyGraphics = options.fancyGraphics
    }

    /**
     * Update the in-memory copy with the changes the user made while the options were reduced.
     */
    @JvmStatic
    fun copyChanges(options: Options, state: GraphicsState) {
        if (options.cloudRenderMode != 0) cloudRenderMode = options.cloudRenderMode
        if (options.particles != 2) particles = options.particles
        if (options.entityShadows) entityShadows = true
        if (state != GraphicsState.MINIMAL || options.ambientOcclusion != 0) ambientOcclusion = options.ambientOcclusion
        if (state != GraphicsState.MINIMAL || options.fancyGraphics) fancyGraphics = options.fancyGraphics
    }

    /**
     * Apply or revert the graphics options for the specified graphics state.
     */
    @JvmStatic
    fun applyOptions(options: Options, state: GraphicsState) {
        val isReduced = state != GraphicsState.DEFAULT
        val isMinimal = state == GraphicsState.MINIMAL

        options.cloudRenderMode = if (isReduced) 0 else cloudRenderMode
        options.particles = if (isReduced) 2 else particles
        options.entityShadows = !isReduced && entityShadows
        options.ambientOcclusion = if (isMinimal) 0 else ambientOcclusion
        options.fancyGraphics = !isMinimal && fancyGraphics
    }
}
