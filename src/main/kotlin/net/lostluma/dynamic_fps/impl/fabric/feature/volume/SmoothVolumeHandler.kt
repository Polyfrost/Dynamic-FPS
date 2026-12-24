package net.lostluma.dynamic_fps.impl.fabric.feature.volume

import java.util.EnumMap
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.minecraft.client.Minecraft
import net.minecraft.sounds.SoundSource

object SmoothVolumeHandler {
    private var active = false
    private var needsUpdating = false

    private val currentOverrides = EnumMap<SoundSource, Float>(SoundSource::class.java)
    private val baseVolumes = EnumMap<SoundSource, Float>(SoundSource::class.java)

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
                updateVolume(source, DynamicFPSMod.volumeMultiplier(source))
            }
        }
    }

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
                updateVolume(source, current)
            }
        }

        if (!didUpdate) {
            needsUpdating = false
        }
    }

    private fun updateVolume(source: SoundSource, multiplier: Float) {
        val options = Minecraft.getInstance().options

        if (multiplier >= 1.0f && !baseVolumes.containsKey(source)) {
            return
        }

        val base = baseVolumes.getOrPut(source) { options.getSoundCategoryVolume(source) }
        options.setSoundCategoryVolume(source, base * multiplier)

        if (multiplier >= 1.0f) {
            baseVolumes.remove(source)
        }
    }
}
