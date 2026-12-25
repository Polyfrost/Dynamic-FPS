package net.lostluma.dynamic_fps.impl.fabric.config.option

import net.lostluma.battery.api.State
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker

/**
 * Condition under which the battery indicator HUD is shown.
 */
enum class BatteryIndicatorCondition {
    /**
     * Never show the battery indicator.
     */
    DISABLED,

    /**
     * Show battery indicator when the battery is being drained.
     */
    DRAINING,

    /**
     * Show battery indicator when the battery is at a critical level.
     */
    CRITICAL,

    /**
     * Show battery indicator at all times.
     */
    CONSTANT,
    ;

    val isConditionMet: Boolean
        get() = when (this) {
            DISABLED -> false
            DRAINING -> isDraining
            CRITICAL -> isDraining && BatteryTracker.charge <= DynamicFPSConfig.INSTANCE.batteryTracker.criticalLevel
            CONSTANT -> true
        }

    private val isDraining: Boolean
        get() = BatteryTracker.status == State.DISCHARGING
}
