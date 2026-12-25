package net.lostluma.dynamic_fps.impl.fabric.feature.state

import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.config.option.IgnoreInitialClick
import net.minecraft.client.Minecraft

object ClickIgnoreHandler {
    private var focusedAt = 0L
    private var wasFocused = false

    fun onFocusPolled(focused: Boolean) {
        if (focused && !wasFocused) {
            focusedAt = System.currentTimeMillis()
        }

        wasFocused = focused
    }

    @JvmStatic
    fun shouldIgnoreClick(): Boolean {
        val config = DynamicFPSConfig.INSTANCE.ignoreInitialClick

        if (config == IgnoreInitialClick.DISABLED) {
            return false
        }

        if (config == IgnoreInitialClick.IN_WORLD && Minecraft.getInstance().screen != null) {
            return false
        }

        return focusedAt + 10 >= System.currentTimeMillis()
    }
}
