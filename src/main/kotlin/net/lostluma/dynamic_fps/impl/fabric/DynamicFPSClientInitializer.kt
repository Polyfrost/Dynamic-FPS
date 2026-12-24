package net.lostluma.dynamic_fps.impl.fabric

import net.lostluma.dynamic_fps.impl.fabric.util.KeyMappingHandler
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer
import net.ornithemc.osl.keybinds.api.KeybindEvents

class DynamicFPSClientInitializer : ClientModInitializer {
    override fun initClient() {
        KeybindEvents.REGISTER_KEYBINDS.register(KeyMappingHandler::registerKeybinds)
    }
}
