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
     * Apply or revert the graphics options for the specified graphics state.
     */
    @JvmStatic
    fun applyOptions(options: Options, state: GraphicsState) {
        if (state == GraphicsState.DEFAULT) {
            options.cloudRenderMode = cloudRenderMode
            options.ambientOcclusion = ambientOcclusion
            options.particles = particles
            options.entityShadows = entityShadows
            options.fancyGraphics = fancyGraphics
        } else {
            options.cloudRenderMode = 0
            options.particles = 2
            options.entityShadows = false

            if (state == GraphicsState.MINIMAL) {
                options.ambientOcclusion = 0
                options.fancyGraphics = false
            }
        }
    }
}
