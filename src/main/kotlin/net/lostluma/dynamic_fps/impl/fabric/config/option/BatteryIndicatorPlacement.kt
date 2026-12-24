package net.lostluma.dynamic_fps.impl.fabric.config.option

import net.minecraft.client.render.Window

/**
 * Screen corner to render the battery indicator in.
 */
enum class BatteryIndicatorPlacement {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    ;

    fun x(window: Window): Int = if (this == TOP_LEFT || this == BOTTOM_LEFT) 4 else window.width - 47

    fun y(window: Window): Int = if (this == TOP_LEFT || this == TOP_RIGHT) 4 else window.height - 20
}
