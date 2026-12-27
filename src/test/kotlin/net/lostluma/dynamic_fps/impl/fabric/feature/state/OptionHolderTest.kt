package net.lostluma.dynamic_fps.impl.fabric.feature.state

import net.lostluma.dynamic_fps.impl.fabric.config.option.GraphicsState
import net.minecraft.client.Options
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class OptionHolderTest {
    private val options = Options().apply {
        cloudRenderMode = 2
        ambientOcclusion = 2
        particles = 0
        entityShadows = true
        fancyGraphics = true
    }

    private fun values() = with(options) { listOf(cloudRenderMode, ambientOcclusion, particles, entityShadows, fancyGraphics) }

    @Test
    fun `changes made while the graphics are reduced are kept`() {
        OptionHolder.copyOptions(options)
        OptionHolder.applyOptions(options, GraphicsState.REDUCED)
        options.fancyGraphics = false
        options.particles = 1

        OptionHolder.copyChanges(options, GraphicsState.REDUCED)
        OptionHolder.applyOptions(options, GraphicsState.DEFAULT)

        assertEquals(listOf(2, 2, 1, true, false), values())
    }

    @Test
    fun `reduced values aren't mistaken for changes`() {
        OptionHolder.copyOptions(options)

        for (state in listOf(GraphicsState.MINIMAL, GraphicsState.REDUCED)) {
            OptionHolder.applyOptions(options, state)
            OptionHolder.copyChanges(options, state)
        }

        OptionHolder.applyOptions(options, GraphicsState.DEFAULT)

        assertEquals(listOf(2, 2, 0, true, true), values())
    }
}
