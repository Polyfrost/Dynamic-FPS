package net.lostluma.dynamic_fps.impl.fabric.util;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.service.Platform;
import net.minecraft.client.options.KeyBinding;
import net.ornithemc.osl.keybinds.api.KeybindRegistry;
import org.lwjgl.input.Keyboard;

public final class KeyMappingHandler {
	private KeyBinding keyMapping;
	private boolean isHoldingKey = false;
	private final String translationKey;
	private final PressHandler pressHandler;

	private static final KeyMappingHandler[] KEY_MAPPING_HANDLERS = {
		new KeyMappingHandler(
			Components.translationKey("key", "toggle_forced"),
			DynamicFPSMod::toggleForceLowFPS
		),
		new KeyMappingHandler(
			Components.translationKey("key", "toggle_disabled"),
			DynamicFPSMod::toggleDisabled
		)
	};

	private KeyMappingHandler(String translationKey, PressHandler pressHandler) {
		this.translationKey = translationKey;
		this.pressHandler = pressHandler;
	}

	public static KeyMappingHandler[] getHandlers() {
		return KEY_MAPPING_HANDLERS;
	}

	/**
	 * Must be called from a KeybindEvents.REGISTER_KEYBINDS listener.
	 */
	public static void registerKeybinds() {
		for (KeyMappingHandler handler : KEY_MAPPING_HANDLERS) {
			handler.keyMapping = KeybindRegistry.register(handler.translationKey, Keyboard.KEY_NONE, "Dynamic FPS");
			Platform.getInstance().registerStartTickEvent(handler::onStartTick);
		}
	}

	public KeyBinding keyMapping() {
		return this.keyMapping;
	}

	private void onStartTick() {
		if (this.keyMapping.isPressed()) {
			if (!this.isHoldingKey) {
				this.pressHandler.handlePress();
			}
			this.isHoldingKey = true;
		} else {
			this.isHoldingKey = false;
		}
	}

	@FunctionalInterface
	private interface PressHandler {
		void handlePress();
	}
}
