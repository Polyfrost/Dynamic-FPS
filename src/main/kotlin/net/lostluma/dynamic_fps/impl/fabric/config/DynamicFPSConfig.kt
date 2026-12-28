package net.lostluma.dynamic_fps.impl.fabric.config

import com.google.gson.annotations.SerializedName
import net.lostluma.dynamic_fps.impl.fabric.PowerState
import net.lostluma.dynamic_fps.impl.fabric.config.option.IgnoreInitialClick
import net.minecraft.sounds.SoundSource

class DynamicFPSConfig private constructor(
    var enabled: Boolean,
    var uncapMenuFrameRate: Boolean,
    var ignoreInitialClick: IgnoreInitialClick,
    val idle: IdleConfig,
    val batteryTracker: BatteryTrackerConfig,
    val volumeTransitionSpeed: VolumeTransitionConfig,
    var downloadNatives: Boolean,
    var mockBatteryData: Boolean,
    @field:SerializedName("states")
    private val configs: Map<PowerState, Config>,
) {
    fun get(state: PowerState): Config = if (state == PowerState.FOCUSED) Config.ACTIVE else configs.getValue(state)

    @Transient
    private var hasUnsavedVolume = false

    fun setVolumeMultiplier(state: PowerState, source: SoundSource, value: Float) {
        val config = get(state)
        if (config.volumeMultiplier(source) == value) return
        config.setVolumeMultiplier(source, value)
        hasUnsavedVolume = true
    }

    /** Leaves the file alone when no volume changed, so edits made to it while the game runs are kept */
    fun saveVolume() {
        if (!hasUnsavedVolume) return
        save()
        hasUnsavedVolume = false
    }

    fun save() = Serialization.save()

    companion object {
        // loading the personalized config reads the defaults, so the order matters
        @JvmField
        val DEFAULTS: DynamicFPSConfig = Serialization.loadDefault()

        @JvmField
        val INSTANCE: DynamicFPSConfig = Serialization.loadPersonalized()

        init {
            for ((state, config) in INSTANCE.configs) {
                config.state = state
            }
        }
    }
}
