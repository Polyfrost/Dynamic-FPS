package net.lostluma.dynamic_fps.impl.fabric.config

import java.util.Locale
import net.lostluma.dynamic_fps.impl.fabric.Constants
import net.lostluma.dynamic_fps.impl.fabric.PowerState
import net.lostluma.dynamic_fps.impl.fabric.config.option.GraphicsState
import net.minecraft.sounds.SoundSource

class Config private constructor(
    frameRateTarget: Int,
    var enableVsync: Boolean,
    private val volumeMultipliers: MutableMap<String, Float>,
    var graphicsState: GraphicsState,
    var showToasts: Boolean,
    var runGarbageCollector: Boolean,
) {
    var frameRateTarget: Int = frameRateTarget
        get() = if (field != -1) field else Constants.NO_FRAME_RATE_LIMIT
        set(value) {
            field = if (value == Constants.NO_FRAME_RATE_LIMIT) -1 else value
        }

    // set by the main config, allows retrieving values from the default power state config
    @Transient
    internal var state: PowerState? = null

    fun volumeMultiplier(source: SoundSource): Float =
        if (rawVolumeMultiplier(SoundSource.MASTER) == 0.0f) 0.0f else rawVolumeMultiplier(source)

    fun rawVolumeMultiplier(source: SoundSource): Float = volumeMultipliers[soundSourceName(source)] ?: 1.0f

    fun setVolumeMultiplier(source: SoundSource, value: Float) {
        val key = soundSourceName(source)
        val defaultConfig = DynamicFPSConfig.DEFAULTS.get(state ?: PowerState.FOCUSED)

        if (value != 1.0f || defaultConfig.rawVolumeMultiplier(source) != 1.0f) {
            volumeMultipliers[key] = value
        } else {
            volumeMultipliers.remove(key) // Same as default value
        }
    }

    private fun soundSourceName(source: SoundSource): String = source.getName().lowercase(Locale.ROOT)

    companion object {
        @JvmField
        val ACTIVE = Config(-1, false, HashMap(), GraphicsState.DEFAULT, true, false)
    }
}
