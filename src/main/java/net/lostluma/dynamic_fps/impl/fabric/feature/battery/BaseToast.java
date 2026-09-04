package net.lostluma.dynamic_fps.impl.fabric.feature.battery;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.util.ResourceLocations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;

public class BaseToast {
	private static final Deque<BaseToast> QUEUE = new ArrayDeque<>();
	private static @Nullable BaseToast current;

	private static final Identifier MOD_ICON = ResourceLocations.of("dynamic_fps", "textures/battery/toast/background_icon.png");
	private static final Identifier BACKGROUND_IMAGE = ResourceLocations.of("dynamic_fps", "textures/battery/toast/background.png");

	private static final int WIDTH = 160;
	private static final int HEIGHT = 32;
	private static final long DURATION_MS = 5000;

	protected Text title;
	protected Text description;
	protected @Nullable Identifier icon;

	private long firstRenderTime = 0;

	protected BaseToast(Text title, Text description, @Nullable Identifier icon) {
		this.title = title;
		this.description = description;
		this.icon = icon;
	}

	protected static void queue(BaseToast toast) {
		QUEUE.add(toast);
	}

	public static void render(GameGui hud) {
		if (!DynamicFPSMod.shouldShowToasts()) {
			return;
		}

		if (current != null && current.progress() > 1.0) {
			current = null;
		}

		if (current == null) {
			current = QUEUE.poll();

			if (current != null) {
				current.firstRenderTime = System.currentTimeMillis();
				current.onFirstRender();
			}
		}

		if (current != null) {
			current.draw(hud);
		}
	}

	private double progress() {
		return (System.currentTimeMillis() - this.firstRenderTime) / (double) DURATION_MS;
	}

	private static int slideOffset(double progress) {
		double e = progress * 2.0;

		if (e > 1.0) {
			e = 2.0 - e;
		}

		e *= 4.0;
		e = 1.0 - e;

		if (e < 0.0) {
			e = 0.0;
		}

		e *= e;
		e *= e;

		return -(int) (e * 36.0);
	}

	private void draw(GameGui hud) {
		Minecraft minecraft = Minecraft.getInstance();
		Window window = new Window(minecraft);

		int x = window.getWidth() - WIDTH - 8;
		int y = 8 + slideOffset(this.progress());

		GlStateManager.pushMatrix();
		GlStateManager.translatef(x, y, 0.0f);

		minecraft.getTextureManager().bind(BACKGROUND_IMAGE);
		GuiElement.drawTexture(0, 0, 0.0f, 0.0f, WIDTH, HEIGHT, WIDTH, HEIGHT, (float) WIDTH, (float) HEIGHT);

		int textX = 8;

		if (this.icon != null) {
			textX += 22;

			minecraft.getTextureManager().bind(MOD_ICON);
			GuiElement.drawTexture(2, 2, 0.0f, 0.0f, 8, 8, 8, 8, 8.0f, 8.0f);

			minecraft.getTextureManager().bind(this.icon);
			GuiElement.drawTexture(8, 8, 0.0f, 0.0f, 16, 16, 16, 16, 16.0f, 16.0f);
		}

		hud.drawString(minecraft.textRenderer, this.title.getFormattedString(), textX, 7, 0xff5f3315);
		hud.drawString(minecraft.textRenderer, this.description.getFormattedString(), textX, 18, 0x000000);

		GlStateManager.popMatrix();
	}

	protected void onFirstRender() {}
}
