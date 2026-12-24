package net.lostluma.dynamic_fps.impl.fabric.config

import net.lostluma.dynamic_fps.impl.fabric.config.option.BatteryIndicatorCondition
import net.lostluma.dynamic_fps.impl.fabric.config.option.BatteryIndicatorPlacement

class BatteryTrackerConfig private constructor(
    var enabled: Boolean,
    var criticalLevel: Int,
    var switchStates: Boolean,
    var notifications: Boolean,
    var showWhenDebug: Boolean,
    val display: DisplayConfig,
) {
    class DisplayConfig private constructor(
        var condition: BatteryIndicatorCondition,
        var placement: BatteryIndicatorPlacement,
    ) {
        val isActive: Boolean
            get() = condition != BatteryIndicatorCondition.DISABLED
    }
}
