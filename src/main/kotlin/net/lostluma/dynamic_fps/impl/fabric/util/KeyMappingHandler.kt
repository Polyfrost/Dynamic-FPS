package net.lostluma.dynamic_fps.impl.fabric.util

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.minecraft.client.KeyMapping
import net.ornithemc.osl.keybinds.api.KeybindRegistry
import org.lwjgl.input.Keyboard

class KeyMappingHandler private constructor(
    private val keyMapping: KeyMapping,
    private val pressHandler: Runnable,
) {
    private var isHoldingKey = false

    private fun onStartTick() {
        val isDown = keyMapping.isDown

        if (isDown && !isHoldingKey) {
            pressHandler.run()
        }

        isHoldingKey = isDown
    }

    companion object {
        /**
         * Must be called from a KeybindEvents.REGISTER_KEYBINDS listener.
         */
        fun registerKeybinds() {
            register("toggle_forced", DynamicFPSMod::toggleForceLowFPS)
            register("toggle_disabled", DynamicFPSMod::toggleDisabled)
        }

        private fun register(name: String, pressHandler: Runnable) {
            val keyMapping = KeybindRegistry.register(Components.translationKey("key", name), Keyboard.KEY_NONE, "Dynamic FPS")
            Services.PLATFORM.registerStartTickEvent(KeyMappingHandler(keyMapping, pressHandler)::onStartTick)
        }
    }
}
