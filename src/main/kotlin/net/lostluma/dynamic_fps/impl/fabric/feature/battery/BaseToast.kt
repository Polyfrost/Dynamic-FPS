package net.lostluma.dynamic_fps.impl.fabric.feature.battery

import com.mojang.blaze3d.platform.GlStateManager
import net.lostluma.dynamic_fps.impl.fabric.Constants
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.render.Window
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

open class BaseToast protected constructor(
    protected var title: Component,
    protected var description: Component,
    protected var icon: ResourceLocation?,
) {
    private var firstRenderTime = 0L

    fun show() {
        firstRenderTime = System.currentTimeMillis()
        onFirstRender()
    }

    fun progress(): Double = (System.currentTimeMillis() - firstRenderTime) / DURATION_MS

    fun draw(hud: Gui) {
        val minecraft = Minecraft.getInstance()
        val window = Window(minecraft)

        val x = window.width - WIDTH - 8
        val y = 8 + slideOffset(progress())

        GlStateManager.pushMatrix()
        GlStateManager.translatef(x.toFloat(), y.toFloat(), 0.0f)

        minecraft.textureManager.bind(BACKGROUND_IMAGE)
        GuiElement.drawTexture(0, 0, 0.0f, 0.0f, WIDTH, HEIGHT, WIDTH, HEIGHT, WIDTH.toFloat(), HEIGHT.toFloat())

        var textX = 8
        val icon = icon

        if (icon != null) {
            textX += 22

            minecraft.textureManager.bind(MOD_ICON)
            GuiElement.drawTexture(2, 2, 0.0f, 0.0f, 8, 8, 8, 8, 8.0f, 8.0f)

            minecraft.textureManager.bind(icon)
            GuiElement.drawTexture(8, 8, 0.0f, 0.0f, 16, 16, 16, 16, 16.0f, 16.0f)
        }

        hud.drawString(minecraft.font, title.formattedString, textX, 7, 0xff5f3315.toInt())
        hud.drawString(minecraft.font, description.formattedString, textX, 18, 0x000000)

        GlStateManager.popMatrix()
    }

    private fun slideOffset(progress: Double): Int {
        var e = progress * 2.0

        if (e > 1.0) {
            e = 2.0 - e
        }

        e *= 4.0
        e = 1.0 - e

        if (e < 0.0) {
            e = 0.0
        }

        e *= e
        e *= e

        return -(e * 36.0).toInt()
    }

    protected open fun onFirstRender() {}

    private companion object {
        val MOD_ICON = ResourceLocation(Constants.MOD_ID, "textures/battery/toast/background_icon.png")
        val BACKGROUND_IMAGE = ResourceLocation(Constants.MOD_ID, "textures/battery/toast/background.png")

        const val WIDTH = 160
        const val HEIGHT = 32
        const val DURATION_MS = 5000.0
    }
}
