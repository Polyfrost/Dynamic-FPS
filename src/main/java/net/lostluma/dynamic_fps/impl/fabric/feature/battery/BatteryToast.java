package net.lostluma.dynamic_fps.impl.fabric.feature.battery;

import net.lostluma.dynamic_fps.impl.fabric.util.Components;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class BatteryToast extends BaseToast {
	private static @Nullable BatteryToast queuedToast;

	private BatteryToast(Component title, ResourceLocation icon) {
		super(title, Components.literal(""), icon);
	}

	/**
	 * Queue some information to be shown as a toast.
	 * If an older toast of the same type is already queued its information will be replaced.
	 */
	public static void queueToast(Component title, ResourceLocation icon) {
		if (queuedToast != null) {
			queuedToast.title = title;
			queuedToast.icon = icon;
		} else {
			queuedToast = new BatteryToast(title, icon);
			queue(queuedToast);
		}
	}

	@Override
	protected void onFirstRender() {
		if (this == queuedToast) {
			queuedToast = null;
		}

		// Initialize when first rendering so the battery percentage is mostly up-to-date
		this.description = Components.translatable("toast", "battery_charge", BatteryTracker.charge());
	}
}
