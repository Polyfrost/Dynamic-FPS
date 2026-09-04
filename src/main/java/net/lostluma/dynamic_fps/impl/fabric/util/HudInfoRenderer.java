package net.lostluma.dynamic_fps.impl.fabric.util;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.config.BatteryTrackerConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig;
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

public final class HudInfoRenderer {
	public static void renderInfo(GameGui hud) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.options.hideGui || minecraft.screen != null) {
			return;
		}

		if (DynamicFPSConfig.INSTANCE.batteryTracker().enabled()) {
			drawBatteryOverlay(hud);
		}

		if (DynamicFPSMod.disabledByUser()) {
			drawCenteredText(hud, Components.translatable("gui", "hud.disabled"));
		} else if (DynamicFPSMod.isForcingLowFPS()) {
			drawCenteredText(hud, Components.translatable("gui", "hud.reducing"));
		}
	}

	private static void drawCenteredText(GameGui hud, Text text) {
		Minecraft minecraft = Minecraft.getInstance();
		int width = new Window(minecraft).getWidth() / 2;

		hud.drawCenteredString(minecraft.textRenderer, text.getFormattedString(), width, 32, -1);
	}

	private static void drawBatteryOverlay(GameGui hud) {
		Minecraft minecraft = Minecraft.getInstance();
		BatteryTrackerConfig config = DynamicFPSConfig.INSTANCE.batteryTracker();

		if ((!config.showWhenDebug() && minecraft.options.debugEnabled) || !BatteryTracker.hasBatteries()) {
			return;
		}

		if (!config.display().condition().isConditionMet()) {
			return;
		}

		int index = BatteryTracker.charge() / 10;
		String type = BatteryUtil.isCharging(BatteryTracker.status()) ? "charging" : "draining";
		Identifier icon = ResourceLocations.of("dynamic_fps", "textures/battery/icon/" + type + "_" + index + ".png");

		int[] position = config.display().placement().get(new Window(minecraft));

		minecraft.getTextureManager().bind(icon);
		GuiElement.drawTexture(position[0], position[1], 0.0f, 0.0f, 16, 16, 16, 16, 16.0f, 16.0f);
		hud.drawString(minecraft.textRenderer, BatteryTracker.charge() + "%", position[0] + 20, position[1] + 4, 0xffffff);
	}
}
