package net.lostluma.dynamic_fps.impl.fabric.feature.state;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.option.IdleCondition;
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker;
import net.lostluma.dynamic_fps.impl.fabric.service.Platform;
import net.lostluma.battery.api.State;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Mouse;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class IdleHandler {
	private static boolean active = false;
	private static boolean wasIdle = false;

	private static long previousActivity = 0L;

	private static double prevX;
	private static double prevY;
	private static double prevZ;
	private static @Nullable Vec3d prevLookVector;

	public static void init() {
		if (active) {
			return;
		}

		DynamicFPSConfig config = DynamicFPSConfig.INSTANCE;

		if (config.idle().timeout() == 0) {
			return;
		}

		if (config.idle().condition() == IdleCondition.ON_BATTERY && !BatteryTracker.hasBatteries()) {
			return;
		}

		active = true;

		Platform.getInstance().registerStartTickEvent(IdleHandler::checkActivity);
	}

	public static void onActivity() {
		previousActivity = System.currentTimeMillis();
	}

	public static boolean isIdle() {
		DynamicFPSConfig config = DynamicFPSConfig.INSTANCE;

		if (config.idle().timeout() == 0) {
			return false;
		}

		if (config.idle().condition() == IdleCondition.ON_BATTERY && !(BatteryTracker.status() == State.DISCHARGING)) {
			return false;
		}

		return (System.currentTimeMillis() - previousActivity) >= (long) config.idle().timeout() * 1000;
	}

	private static void checkActivity() {
		checkPlayerActivity();
		checkMouseActivity();

		boolean idle = isIdle();

		if (idle != wasIdle) {
			wasIdle = idle;
			DynamicFPSMod.onStatusChanged(!idle);
		}
	}

	private static void checkPlayerActivity() {
		LocalClientPlayerEntity player = Minecraft.getInstance().player;

		if (player == null) {
			return;
		}

		Vec3d lookVector = player.getLookVector();

		if (player.x != prevX || player.y != prevY || player.z != prevZ || prevLookVector == null
			|| lookVector.x != prevLookVector.x || lookVector.y != prevLookVector.y || lookVector.z != prevLookVector.z) {
			onActivity();
		}

		prevX = player.x;
		prevY = player.y;
		prevZ = player.z;
		prevLookVector = lookVector;
	}

	// LWJGL2 has no raw cursor-move callback (unlike GLFW), so we check the per-tick mouse delta instead.
	private static void checkMouseActivity() {
		Mouse mouse = Minecraft.getInstance().mouse;

		if (mouse.x != 0 || mouse.y != 0) {
			onActivity();
		}
	}
}
