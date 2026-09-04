package net.lostluma.dynamic_fps.impl.fabric.feature.state;

import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.option.IgnoreInitialClick;
import net.minecraft.client.Minecraft;

public class ClickIgnoreHandler {
	private static long focusedAt = 0L;
	private static boolean wasFocused = false;

	public static boolean isFeatureActive() {
		return DynamicFPSConfig.INSTANCE.ignoreInitialClick() != IgnoreInitialClick.DISABLED;
	}

	public static void onFocusPolled(boolean focused) {
		if (focused && !wasFocused) {
			focusedAt = System.currentTimeMillis();
		}

		wasFocused = focused;
	}

	public static boolean shouldIgnoreClick() {
		IgnoreInitialClick config = DynamicFPSConfig.INSTANCE.ignoreInitialClick();

		if (config == IgnoreInitialClick.DISABLED) {
			return false;
		}

		if (config == IgnoreInitialClick.IN_WORLD && Minecraft.getInstance().screen != null) {
			return false;
		}

		return focusedAt + 10 >= System.currentTimeMillis();
	}
}
