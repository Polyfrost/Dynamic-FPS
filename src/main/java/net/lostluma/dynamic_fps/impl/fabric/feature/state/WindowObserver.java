package net.lostluma.dynamic_fps.impl.fabric.feature.state;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class WindowObserver {
	private boolean isFocused;
	private boolean isHovered;
	private boolean isIconified;

	public WindowObserver() {
		this.isFocused = Display.isActive();
		this.isHovered = Mouse.isInsideWindow();
		this.isIconified = !Display.isVisible();

		ClickIgnoreHandler.onFocusPolled(this.isFocused);
	}

	public boolean isFocused() {
		return this.isFocused;
	}

	public boolean isHovered() {
		return this.isHovered;
	}

	public boolean isIconified() {
		return this.isIconified;
	}

	// poll on tick because no glfw
	public void poll() {
		boolean focused = Display.isActive();
		boolean hovered = Mouse.isInsideWindow();
		boolean iconified = !Display.isVisible();

		ClickIgnoreHandler.onFocusPolled(focused);

		if (focused != this.isFocused || hovered != this.isHovered || iconified != this.isIconified) {
			this.isFocused = focused;
			this.isHovered = hovered;
			this.isIconified = iconified;

			DynamicFPSMod.onStatusChanged(true);
		}
	}
}
