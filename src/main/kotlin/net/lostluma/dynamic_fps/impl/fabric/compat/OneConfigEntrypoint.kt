package net.lostluma.dynamic_fps.impl.fabric.compat

import kotlin.math.roundToInt
import net.lostluma.dynamic_fps.impl.fabric.Constants
import net.lostluma.dynamic_fps.impl.fabric.PowerState
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler
import net.minecraft.sounds.SoundSource
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.ValueFormatter
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.config.v1.dsl.category
import org.polyfrost.oneconfig.api.config.v1.dsl.saveFunction
import org.polyfrost.oneconfig.api.config.v1.dsl.subcategory
import org.polyfrost.oneconfig.api.config.v1.dsl.visualizer

/**
 * Only loaded when OneConfig is installed.
 */
class OneConfigEntrypoint : ConfigEntrypoint {
    override fun registerConfigs(context: ConfigEntrypoint.Context) {
        context.register(VolumeConfig())
    }

    private class VolumeConfig : Config(Constants.MOD_ID, "/assets/dynamic_fps/textures/icon.png", "Dynamic FPS", Category.PERFORMANCE) {
        override fun makeTree(): Tree {
            val tree = Tree.tree(id)
            // the values live in dynamic_fps.json, so OneConfig must not store its own copy
            tree.saveFunction = Runnable(DynamicFPSConfig.INSTANCE::saveVolume)

            for (state in listOf(PowerState.UNFOCUSED, PowerState.INVISIBLE, PowerState.HOVERED, PowerState.ABANDONED)) {
                for (source in SoundSource.values()) {
                    tree.put(volumeSlider(state, source))
                }
            }

            return tree
        }

        override fun restoreDefaults() = Unit

        private fun volumeSlider(state: PowerState, source: SoundSource): Property<Float> {
            val config = DynamicFPSConfig.INSTANCE
            val stateName = state.name.lowercase()

            val slider = Properties.functional(
                getter = { config.get(state).volumeMultiplier(source) },
                setter = {
                    config.setVolumeMultiplier(state, source, it)
                    SmoothVolumeHandler.onStateChange()
                },
                id = "${stateName}_${source.getName()}",
                name = "soundCategory.${source.getName()}",
                type = Float::class.javaObjectType,
            )

            slider.visualizer = Visualizer.SliderVisualizer::class.java
            slider.category = "config.dynamic_fps.category.$stateName"
            slider.subcategory = "config.dynamic_fps.volume_multiplier"
            slider.addMetadata("min", 0.0f)
            slider.addMetadata("max", 1.0f)
            slider.addMetadata("step", 0.05f)
            slider.addMetadata("formatter", ValueFormatter { "${(it.toFloat() * 100).roundToInt()}%" })
            slider.addMetadata("default", DynamicFPSConfig.DEFAULTS.get(state).volumeMultiplier(source))
            return slider
        }
    }
}
