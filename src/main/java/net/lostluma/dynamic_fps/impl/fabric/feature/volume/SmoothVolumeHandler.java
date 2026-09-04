package net.lostluma.dynamic_fps.impl.fabric.feature.volume;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.VolumeTransitionConfig;
import net.lostluma.dynamic_fps.impl.fabric.service.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.sound.SoundCategory;

import java.util.EnumMap;
import java.util.Map;

public class SmoothVolumeHandler {
	private static boolean active = false;
	private static boolean needsUpdating = false;

	private static final Map<SoundCategory, Float> currentOverrides = new EnumMap<>(SoundCategory.class);
	private static final Map<SoundCategory, Float> baseVolumes = new EnumMap<>(SoundCategory.class);

	public static void init() {
		if (active || !DynamicFPSConfig.INSTANCE.volumeTransitionSpeed().isActive()) {
			return;
		}

		active = true;
		Platform.getInstance().registerStartTickEvent(SmoothVolumeHandler::tickVolumes);
	}

	public static void onStateChange() {
		if (active) {
			needsUpdating = true;
		} else {
			for (SoundCategory source : SoundCategory.values()) {
				updateVolume(source, DynamicFPSMod.volumeMultiplier(source));
			}
		}
	}

	public static float volumeMultiplier(SoundCategory source) {
		if (!active) {
			return DynamicFPSMod.volumeMultiplier(source);
		} else {
			return currentOverrides.getOrDefault(source, 1.0f);
		}
	}

	private static void tickVolumes() {
		if (!needsUpdating) {
			return;
		}

		boolean didUpdate = false;
		VolumeTransitionConfig config = DynamicFPSConfig.INSTANCE.volumeTransitionSpeed();

		for (SoundCategory source : SoundCategory.values()) {
			float desired = DynamicFPSMod.volumeMultiplier(source);
			float current = currentOverrides.getOrDefault(source, 1.0f);

			if (current != desired) {
				didUpdate = true;

				if (current < desired) {
					current = Math.min(desired, current + config.getUp() / 20.0f);
				} else {
					current = Math.max(desired, current - config.getDown() / 20.0f);
				}

				currentOverrides.put(source, current);
				updateVolume(source, current);
			}
		}

		if (!didUpdate) {
			needsUpdating = false;
		}
	}

	private static void updateVolume(SoundCategory source, float multiplier) {
		GameOptions options = Minecraft.getInstance().options;

		if (multiplier >= 1.0f && !baseVolumes.containsKey(source)) {
			return;
		}

		float base = baseVolumes.computeIfAbsent(source, options::getSoundCategoryVolume);
		options.setSoundCategoryVolume(source, base * multiplier);

		if (multiplier >= 1.0f) {
			baseVolumes.remove(source);
		}
	}
}
