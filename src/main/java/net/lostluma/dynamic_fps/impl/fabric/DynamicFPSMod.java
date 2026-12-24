package net.lostluma.dynamic_fps.impl.fabric;

import net.lostluma.dynamic_fps.impl.fabric.config.BatteryTrackerConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.Config;
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.option.GraphicsState;
import net.lostluma.dynamic_fps.impl.fabric.service.ModCompat;
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryToast;
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker;
import net.lostluma.dynamic_fps.impl.fabric.feature.state.IdleHandler;
import net.lostluma.dynamic_fps.impl.fabric.service.Platform;
import net.lostluma.dynamic_fps.impl.fabric.util.BatteryUtil;
import net.lostluma.dynamic_fps.impl.fabric.util.Components;
import net.lostluma.dynamic_fps.impl.fabric.util.Logging;
import net.lostluma.dynamic_fps.impl.fabric.feature.state.OptionHolder;
import net.lostluma.dynamic_fps.impl.fabric.util.ResourceLocations;
import net.lostluma.dynamic_fps.impl.fabric.util.Threads;
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler;
import net.lostluma.dynamic_fps.impl.fabric.feature.state.WindowObserver;
import net.lostluma.battery.api.State;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.OpenGLException;

import java.util.ArrayList;
import java.util.List;

public class DynamicFPSMod {
	private static Config config = Config.ACTIVE;
	private static PowerState state = PowerState.FOCUSED;

	private static boolean isForcingLowFPS = false;
	private static boolean isKeybindDisabled = false;

	private static @Nullable WindowObserver window;

	// Internal "API" for Dynamic FPS itself

	public static void init() {
		doInit();
	}

	public static boolean disabledByUser() {
		return isKeybindDisabled;
	}

	public static @Nullable WindowObserver getWindow() {
		return window;
	}

	public static boolean isDisabled() {
		return isKeybindDisabled || !DynamicFPSConfig.INSTANCE.enabled() || ModCompat.getInstance().isDisabled();
	}

	public static String whyIsTheModNotWorking() {
		List<String> results = new ArrayList<>();

		if (isKeybindDisabled) {
			results.add("keybinding");
		}

		if (!DynamicFPSConfig.INSTANCE.enabled()) {
			results.add("mod config");
		}

		if (ModCompat.getInstance().isDisabled()) {
			results.add("another mod");
		}

		return String.join(", ", results);
	}

	public static void toggleDisabled() {
		isKeybindDisabled = !isKeybindDisabled;
		onStatusChanged(true);
	}

	public static void onConfigChanged() {
		doInit();
		DynamicFPSConfig.INSTANCE.save();
		checkForStateChanges(); // The unplugged state may now be enabled or disabled
	}

	public static void onStatusChanged(boolean userInitiated) {
		// Ensure game runs at full speed when
		// Returning without giving any other input
		if (userInitiated) {
			IdleHandler.onActivity();
		}

		checkForStateChanges();
	}

	public static PowerState powerState() {
		return state;
	}

	public static boolean isForcingLowFPS() {
		return isForcingLowFPS;
	}

	public static void toggleForceLowFPS() {
		isForcingLowFPS = !isForcingLowFPS;
		onStatusChanged(true);
	}

	/**
	 * LWJGL2 has no window handle to key GLFW callbacks on, so the window is polled once per tick instead.
	 */
	public static void setWindow() {
		window = new WindowObserver();
		Platform.getInstance().registerStartTickEvent(DynamicFPSMod::pollWindow);

		checkForStateChanges();
	}

	private static void pollWindow() {
		if (window != null) {
			window.poll();
		}
	}

	public static int targetFrameRate() {
		return config.frameRateTarget();
	}

	public static boolean enableVsync() {
		return config.enableVsync();
	}

	public static float volumeMultiplier(SoundSource source) {
		return config.volumeMultiplier(source);
	}

	public static boolean shouldShowToasts() {
		return config.showToasts();
	}

	public static GraphicsState graphicsState() {
		return config.graphicsState();
	}

	public static boolean shouldShowLevels() {
		return true;
	}

	public static void onBatteryChargeChanged(int before, int after) {
		int percentage = DynamicFPSConfig.INSTANCE.batteryTracker().criticalLevel();

		if (before > percentage && after <= percentage) {
			showNotification("battery_critical", "reminder");
		}
	}

	public static void onBatteryStatusChanged(State before, State after) {
		if (before == State.DISCHARGING && BatteryUtil.isCharging(after)) {
			showNotification("battery_charging", "charging");
		} else if (BatteryUtil.isCharging(before) && after == State.DISCHARGING) {
			showNotification("battery_draining", "draining");
		}
	}

	// Internal logic

	private static void doInit() {
		SmoothVolumeHandler.init();

		if (!BatteryTracker.isFeatureEnabled()) {
			IdleHandler.init();
		} else {
			// Run battery tracker init on its own thread to ensure
			// The initial library download doesn't block rendering
			Threads.create("init", () -> {
				BatteryTracker.init();
				// The idle handler must be initialized later,
				// Since it queries whether there are batteries available
				Threads.runOnMainThread(IdleHandler::init);
			});
		}
	}

	private static void showNotification(String titleTranslationKey, String iconPath) {
		if (!DynamicFPSConfig.INSTANCE.batteryTracker().notifications()) {
			return;
		}

		Component title = Components.translatable("toast", titleTranslationKey);
		ResourceLocation icon = ResourceLocations.of("dynamic_fps", "textures/battery/toast/" + iconPath + ".png");

		BatteryToast.queueToast(title, icon);
	}

	@SuppressWarnings("squid:S1215") // Garbage collector call
	public static void handleStateChange(PowerState previous, PowerState current) {
		Minecraft minecraft = Minecraft.getInstance();

		if (Constants.DEBUG) {
			Logging.getLogger().info("State changed from {} to {}.", previous, current);
		}

		Config before = config;
		config = DynamicFPSConfig.INSTANCE.get(current);

		if (config.runGarbageCollector()) {
			System.gc();
		}

		SmoothVolumeHandler.onStateChange();

		if (before.graphicsState() != config.graphicsState()) {
			if (before.graphicsState() == GraphicsState.DEFAULT) {
				OptionHolder.copyOptions(minecraft.options);
			}

			OptionHolder.applyOptions(minecraft.options, config.graphicsState());
		}

		// The FOCUSED config doesn't have the user's actual vsync preference sadly ...
		boolean enableVsync = current != PowerState.FOCUSED ? config.enableVsync() : minecraft.options.vsync;

		if (enableVsync != before.enableVsync()) {
			// 1.8.9 doesn't re-apply vsync every frame like modern Minecraft does,
			// so we apply it directly here instead of overriding a per-frame read.
			try {
				Display.setVSyncEnabled(enableVsync);
			} catch (OpenGLException e) {
				Logging.getLogger().warn("Failed to apply vsync preference!", e);
			}
		}
	}

	private static void checkForStateChanges() {
		Minecraft minecraft = Minecraft.getInstance();

		if (window == null) {
			return;
		}

		if (minecraft.isSameThread()) {
			checkForStateChanges0();
		} else {
			// Schedule check for the beginning of the next frame
			Threads.runOnMainThread(DynamicFPSMod::checkForStateChanges0);
		}
	}

	private static void checkForStateChanges0() {
		PowerState current;
		BatteryTrackerConfig batteryTracking = DynamicFPSConfig.INSTANCE.batteryTracker();

		if (isDisabled()) {
			current = PowerState.FOCUSED;
		} else if (isForcingLowFPS) {
			current = PowerState.UNFOCUSED;
		} else if (window.isFocused()) {
			if (IdleHandler.isIdle()) {
				current = PowerState.ABANDONED;
			} else if (batteryTracking.enabled() && batteryTracking.switchStates() && BatteryTracker.status() == State.DISCHARGING) {
				current = PowerState.UNPLUGGED;
			} else {
				current = PowerState.FOCUSED; // Default
			}
		} else if (window.isHovered()) {
			current = PowerState.HOVERED;
		} else if (!window.isIconified()) {
			current = PowerState.UNFOCUSED;
		} else {
			current = PowerState.INVISIBLE;
		}

		if (state != current) {
			PowerState previous = state;
			state = current;

			handleStateChange(previous, current);
		}
	}
}
