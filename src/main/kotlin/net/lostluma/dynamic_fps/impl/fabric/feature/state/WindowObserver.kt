package net.lostluma.dynamic_fps.impl.fabric.feature.state

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import org.lwjgl.input.Mouse
import org.lwjgl.opengl.Display

class WindowObserver {
    var isFocused = Display.isActive()
        private set

    var isHovered = Mouse.isInsideWindow()
        private set

    var isIconified = !Display.isVisible()
        private set

    init {
        ClickIgnoreHandler.onFocusPolled(isFocused)
    }

    // poll on tick because no glfw
    fun poll() {
        val focused = Display.isActive()
        val hovered = Mouse.isInsideWindow()
        val iconified = !Display.isVisible()

        ClickIgnoreHandler.onFocusPolled(focused)

        if (focused != isFocused || hovered != isHovered || iconified != isIconified) {
            isFocused = focused
            isHovered = hovered
            isIconified = iconified

            DynamicFPSMod.onStatusChanged(true)
        }
    }
}
