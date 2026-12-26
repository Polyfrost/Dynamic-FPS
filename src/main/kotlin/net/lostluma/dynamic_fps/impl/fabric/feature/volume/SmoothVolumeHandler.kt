package net.lostluma.dynamic_fps.impl.fabric.feature.volume

import java.util.EnumMap
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.minecraft.client.Minecraft
import net.minecraft.sounds.SoundSource

object SmoothVolumeHandler {
    // the game stops sounds for good and skips new ones at a volume of 0, while OpenAL Soft keeps them running
    // without mixing them below 0.00001
    private const val SILENT = 0.000001f

    private var active = false
    private var needsUpdating = false

    private val currentOverrides = EnumMap<SoundSource, Float>(SoundSource::class.java)

    fun init() {
        if (active || !DynamicFPSConfig.INSTANCE.volumeTransitionSpeed.isActive) {
            return
        }

        active = true
        Services.PLATFORM.registerStartTickEvent(::tickVolumes)
    }

    fun onStateChange() {
        if (active) {
            needsUpdating = true
        } else {
            for (source in SoundSource.values()) {
                val multiplier = DynamicFPSMod.volumeMultiplier(source)

                // an update also stops sounds that are silent on their own right now, such as a minecart that stands still
                if (currentOverrides.put(source, multiplier) ?: 1.0f != multiplier) {
                    updateVolume(source)
                }
            }
        }
    }

    @JvmStatic
    fun volumeMultiplier(source: SoundSource): Float = maxOf(currentOverrides[source] ?: 1.0f, SILENT)

    private fun tickVolumes() {
        if (!needsUpdating) {
            return
        }

        var didUpdate = false
        val config = DynamicFPSConfig.INSTANCE.volumeTransitionSpeed

        for (source in SoundSource.values()) {
            val desired = DynamicFPSMod.volumeMultiplier(source)
            var current = currentOverrides[source] ?: 1.0f

            if (current != desired) {
                didUpdate = true

                current = if (current < desired) {
                    minOf(desired, current + config.upSpeed / 20.0f)
                } else {
                    maxOf(desired, current - config.downSpeed / 20.0f)
                }

                currentOverrides[source] = current
                updateVolume(source)
            }
        }

        if (!didUpdate) {
            needsUpdating = false
        }
    }

    private fun updateVolume(source: SoundSource) {
        val minecraft = Minecraft.getInstance()
        // the mixins to the sound engine apply the multiplier, so the option keeps the user's value
        minecraft.soundManager.updateSourceVolume(source, minecraft.options.getSoundCategoryVolume(source))
    }
}
