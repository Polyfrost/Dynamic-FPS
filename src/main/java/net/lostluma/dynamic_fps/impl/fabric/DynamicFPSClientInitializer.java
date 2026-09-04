package net.lostluma.dynamic_fps.impl.fabric;

import net.lostluma.dynamic_fps.impl.fabric.util.KeyMappingHandler;
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;
import net.ornithemc.osl.keybinds.api.KeybindEvents;

public class DynamicFPSClientInitializer implements ClientModInitializer {
	@Override
	public void initClient() {
		KeybindEvents.REGISTER_KEYBINDS.register(KeyMappingHandler::registerKeybinds);
	}
}
