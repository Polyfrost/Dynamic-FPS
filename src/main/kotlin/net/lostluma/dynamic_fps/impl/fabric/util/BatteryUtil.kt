package net.lostluma.dynamic_fps.impl.fabric.util

import net.lostluma.battery.api.State

/**
 * Whether the state is charging or full.
 */
val State.isCharging: Boolean
    // Some devices seem to like frantically changing from
    // Charging to full, even when the battery is not full
    // Prevents frequent HUD changes and notification spam
    get() = this == State.CHARGING || this == State.FULL
