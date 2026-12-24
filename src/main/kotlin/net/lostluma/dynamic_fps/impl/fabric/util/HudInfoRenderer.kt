package net.lostluma.dynamic_fps.impl.fabric.util

import net.lostluma.dynamic_fps.impl.fabric.Constants
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.render.Window
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

object HudInfoRenderer {
    @JvmStatic
    fun renderInfo(hud: Gui) {
        val minecraft = Minecraft.getInstance()

        if (minecraft.options.hideGui || minecraft.screen != null) {
            return
        }

        if (DynamicFPSConfig.INSTANCE.batteryTracker.enabled) {
            drawBatteryOverlay(hud)
        }

        if (DynamicFPSMod.disabledByUser()) {
            drawCenteredText(hud, Components.translatable("gui", "hud.disabled"))
        } else if (DynamicFPSMod.isForcingLowFPS) {
            drawCenteredText(hud, Components.translatable("gui", "hud.reducing"))
        }
    }

    private fun drawCenteredText(hud: Gui, text: Component) {
        val minecraft = Minecraft.getInstance()
        val width = Window(minecraft).width / 2

        hud.drawCenteredString(minecraft.font, text.formattedString, width, 32, -1)
    }

    private fun drawBatteryOverlay(hud: Gui) {
        val minecraft = Minecraft.getInstance()
        val config = DynamicFPSConfig.INSTANCE.batteryTracker

        if ((!config.showWhenDebug && minecraft.options.debugEnabled) || !BatteryTracker.hasBatteries) {
            return
        }

        if (!config.display.condition.isConditionMet) {
            return
        }

        val index = BatteryTracker.charge / 10
        val type = if (BatteryTracker.status.isCharging) "charging" else "draining"
        val icon = ResourceLocation(Constants.MOD_ID, "textures/battery/icon/${type}_$index.png")

        val window = Window(minecraft)
        val x = config.display.placement.x(window)
        val y = config.display.placement.y(window)

        minecraft.textureManager.bind(icon)
        GuiElement.drawTexture(x, y, 0.0f, 0.0f, 16, 16, 16, 16, 16.0f, 16.0f)
        hud.drawString(minecraft.font, "${BatteryTracker.charge}%", x + 20, y + 4, 0xffffff)
    }
}
