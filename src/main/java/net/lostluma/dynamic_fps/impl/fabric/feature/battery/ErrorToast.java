package net.lostluma.dynamic_fps.impl.fabric.feature.battery;

import net.lostluma.dynamic_fps.impl.fabric.util.Components;
import net.minecraft.text.Text;

public class ErrorToast extends BaseToast {
	private static final Text TITLE = Components.translatable("toast", "error");

	private ErrorToast(Text description) {
		super(TITLE, description, null);
	}

	/**
	 * Queue some information to be shown as a toast.
	 */
	public static void queueToast(Text description) {
		queue(new ErrorToast(description));
	}
}
