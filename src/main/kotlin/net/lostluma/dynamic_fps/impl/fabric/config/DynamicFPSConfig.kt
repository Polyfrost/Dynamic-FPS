package net.lostluma.dynamic_fps.impl.fabric.config

import com.google.gson.annotations.SerializedName
import net.lostluma.dynamic_fps.impl.fabric.PowerState
import net.lostluma.dynamic_fps.impl.fabric.config.option.IgnoreInitialClick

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
