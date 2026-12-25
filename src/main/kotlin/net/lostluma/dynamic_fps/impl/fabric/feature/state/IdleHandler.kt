package net.lostluma.dynamic_fps.impl.fabric.feature.state

import net.lostluma.battery.api.State
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.config.option.IdleCondition
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.minecraft.client.Minecraft
import net.minecraft.world.phys.Vec3

// PolyPlus calls onActivity and isIdle through reflection, so they need to stay static methods.
object IdleHandler {
    private var active = false
    private var wasIdle = false

    private var previousActivity = 0L

    private var prevX = 0.0
    private var prevY = 0.0
    private var prevZ = 0.0
    private var prevLookVector: Vec3? = null

    fun init() {
        if (active) {
            return
        }

        val config = DynamicFPSConfig.INSTANCE.idle

        if (config.timeout == 0) {
            return
        }

        if (config.condition == IdleCondition.ON_BATTERY && !BatteryTracker.hasBatteries) {
            return
        }

        active = true

        Services.PLATFORM.registerStartTickEvent(::checkActivity)
    }

    @JvmStatic
    fun onActivity() {
        previousActivity = System.currentTimeMillis()
    }

    @JvmStatic
    fun isIdle(): Boolean {
        val config = DynamicFPSConfig.INSTANCE.idle

        if (config.timeout == 0) {
            return false
        }

        if (config.condition == IdleCondition.ON_BATTERY && BatteryTracker.status != State.DISCHARGING) {
            return false
        }

        return System.currentTimeMillis() - previousActivity >= config.timeout * 1000L
    }

    private fun checkActivity() {
        checkPlayerActivity()
        checkMouseActivity()

        val idle = isIdle()

        if (idle != wasIdle) {
            wasIdle = idle
            DynamicFPSMod.onStatusChanged(!idle)
        }
    }

    private fun checkPlayerActivity() {
        val player = Minecraft.getInstance().player ?: return

        val lookVector = player.lookVector
        val previous = prevLookVector

        if (player.x != prevX || player.y != prevY || player.z != prevZ || previous == null ||
            lookVector.x != previous.x || lookVector.y != previous.y || lookVector.z != previous.z
        ) {
            onActivity()
        }

        prevX = player.x
        prevY = player.y
        prevZ = player.z
        prevLookVector = lookVector
    }

    // LWJGL2 has no raw cursor-move callback (unlike GLFW), so we check the per-tick mouse delta instead.
    private fun checkMouseActivity() {
        val mouse = Minecraft.getInstance().mouse

        if (mouse.x != 0 || mouse.y != 0) {
            onActivity()
        }
    }
}
