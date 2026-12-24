package net.lostluma.dynamic_fps.impl.fabric.feature.battery;

import net.lostluma.dynamic_fps.impl.fabric.util.Components;
import net.minecraft.network.chat.Component;

public class ErrorToast extends BaseToast {
	private static final Component TITLE = Components.translatable("toast", "error");

	private ErrorToast(Component description) {
		super(TITLE, description, null);
	}

	/**
	 * Queue some information to be shown as a toast.
	 */
	public static void queueToast(Component description) {
		queue(new ErrorToast(description));
	}
}
