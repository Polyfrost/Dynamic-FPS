package net.lostluma.dynamic_fps.impl.fabric

import net.lostluma.battery.api.State
import net.lostluma.dynamic_fps.impl.fabric.config.Config
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.config.option.GraphicsState
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryToast
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker
import net.lostluma.dynamic_fps.impl.fabric.feature.state.IdleHandler
import net.lostluma.dynamic_fps.impl.fabric.feature.state.OptionHolder
import net.lostluma.dynamic_fps.impl.fabric.feature.state.WindowObserver
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.lostluma.dynamic_fps.impl.fabric.util.Components
import net.lostluma.dynamic_fps.impl.fabric.util.Logging
import net.lostluma.dynamic_fps.impl.fabric.util.Threads
import net.lostluma.dynamic_fps.impl.fabric.util.isCharging
import net.minecraft.client.Minecraft
import net.minecraft.client.render.platform.GLX
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundSource
import org.lwjgl.input.Mouse
import org.lwjgl.opengl.Display
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL30
import org.lwjgl.opengl.OpenGLException

// PolyPlus calls disabledByUser, toggleDisabled and isDisabled through reflection and mixes into
// powerState and checkForRender(long), so these need to stay static methods with the same names.
object DynamicFPSMod {
    private var config = Config.ACTIVE
    private var state = PowerState.FOCUSED

    private var isKeybindDisabled = false

    private var window: WindowObserver? = null

    private var lastRender = 0L
    private var renderedCurrentFrame = true

    // one more frame is drawn after a state change, so it shows up on screen immediately,
    // and whenever the framebuffer doesn't have the last frame, such as after a resize
    private var hasRenderedLastFrame = false

    var isForcingLowFPS = false
        private set

    @JvmStatic
    fun init() {
        SmoothVolumeHandler.init()

        if (!BatteryTracker.isFeatureEnabled) {
            IdleHandler.init()
        } else {
            // Run battery tracker init on its own thread to ensure
            // The initial library download doesn't block rendering
            Threads.create("init") {
                BatteryTracker.init()
                // The idle handler must be initialized later,
                // Since it queries whether there are batteries available
                Threads.runOnMainThread(IdleHandler::init)
            }
        }
    }

    @JvmStatic
    fun disabledByUser(): Boolean = isKeybindDisabled

    @JvmStatic
    fun isDisabled(): Boolean = isKeybindDisabled || !DynamicFPSConfig.INSTANCE.enabled || Services.MOD_COMPAT.isDisabled

    fun whyIsTheModNotWorking(): String {
        val results = ArrayList<String>()

        if (isKeybindDisabled) {
            results.add("keybinding")
        }

        if (!DynamicFPSConfig.INSTANCE.enabled) {
            results.add("mod config")
        }

        if (Services.MOD_COMPAT.isDisabled) {
            results.add("another mod")
        }

        return results.joinToString(", ")
    }

    @JvmStatic
    fun toggleDisabled() {
        isKeybindDisabled = !isKeybindDisabled
        onStatusChanged(true)
    }

    fun onConfigChanged() {
        init()
        DynamicFPSConfig.INSTANCE.save()
        checkForStateChanges() // The unplugged state may now be enabled or disabled
    }

    fun onStatusChanged(userInitiated: Boolean) {
        // Ensure game runs at full speed when
        // Returning without giving any other input
        if (userInitiated) {
            IdleHandler.onActivity()
        }

        checkForStateChanges()
    }

    @JvmStatic
    fun powerState(): PowerState = state

    fun toggleForceLowFPS() {
        isForcingLowFPS = !isForcingLowFPS
        onStatusChanged(true)
    }

    /**
     * LWJGL2 has no window handle to key GLFW callbacks on, so the window is polled once per tick instead.
     */
    @JvmStatic
    fun setWindow() {
        val observer = WindowObserver()
        window = observer
        Services.PLATFORM.registerStartTickEvent(observer::poll)

        checkForStateChanges()
    }

    @JvmStatic
    fun targetFrameRate(): Int = config.frameRateTarget

    /**
     * Whether the game should draw the current frame. Called once per game loop.
     */
    @JvmStatic
    fun checkForRender(): Boolean {
        val now = System.currentTimeMillis()
        val timeSinceLastRender = now - lastRender

        renderedCurrentFrame = checkForRender(timeSinceLastRender)

        if (renderedCurrentFrame) {
            // counting from when the frame was due keeps the average at the target
            lastRender = (lastRender + frameTime()).coerceIn(now - frameTime(), now)
        } else {
            pauseIfInactive(timeSinceLastRender)
        }

        return renderedCurrentFrame
    }

    @JvmStatic
    fun renderedCurrentFrame(): Boolean = renderedCurrentFrame

    @JvmStatic
    fun onFramebufferCleared() {
        hasRenderedLastFrame = false
    }

    @JvmStatic
    fun graphicsState(): GraphicsState = config.graphicsState

    fun volumeMultiplier(source: SoundSource): Float = config.volumeMultiplier(source)

    fun shouldShowToasts(): Boolean = config.showToasts

    fun onBatteryChargeChanged(before: Int, after: Int) {
        val percentage = DynamicFPSConfig.INSTANCE.batteryTracker.criticalLevel

        if (before > percentage && after <= percentage) {
            showNotification("battery_critical", "reminder")
        }
    }

    fun onBatteryStatusChanged(before: State, after: State) {
        if (before == State.DISCHARGING && after.isCharging) {
            showNotification("battery_charging", "charging")
        } else if (before.isCharging && after == State.DISCHARGING) {
            showNotification("battery_draining", "draining")
        }
    }

    @JvmStatic
    private fun checkForRender(timeSinceLastRender: Long): Boolean {
        val target = targetFrameRate()

        if (target >= Constants.MIN_FRAME_RATE_LIMIT) {
            hasRenderedLastFrame = false
            return true
        }

        Services.MOD_COMPAT.requestFramebuffer()

        // without a framebuffer there is no last frame to keep showing
        if (!GLX.useFbo() || GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING) == 0) {
            hasRenderedLastFrame = false
            return true
        }

        if (!hasRenderedLastFrame) {
            hasRenderedLastFrame = true
            return true
        }

        return target != 0 && timeSinceLastRender >= frameTime()
    }

    private fun frameTime(): Long = 1000L / targetFrameRate().coerceAtLeast(1)

    // GameRenderer does the same, but only for frames that are drawn
    private fun pauseIfInactive(timeSinceLastRender: Long) {
        val minecraft = Minecraft.getInstance()
        val options = minecraft.options

        if (timeSinceLastRender > 500L && options.pauseOnUnfocus && !Display.isActive() && !(options.touchscreen && Mouse.isButtonDown(1))) {
            minecraft.pauseGame()
        }
    }

    private fun showNotification(titleTranslationKey: String, iconPath: String) {
        if (!DynamicFPSConfig.INSTANCE.batteryTracker.notifications) {
            return
        }

        val title = Components.translatable("toast", titleTranslationKey)
        val icon = ResourceLocation(Constants.MOD_ID, "textures/battery/toast/$iconPath.png")

        BatteryToast.queueToast(title, icon)
    }

    // users opt in to the garbage collector call per power state
    @Suppress("ExplicitGarbageCollectionCall")
    private fun handleStateChange(previous: PowerState, current: PowerState) {
        val minecraft = Minecraft.getInstance()

        if (Constants.DEBUG) {
            Logging.LOGGER.info("State changed from {} to {}.", previous, current)
        }

        val before = config
        config = DynamicFPSConfig.INSTANCE.get(current)
        hasRenderedLastFrame = false

        if (config.runGarbageCollector) {
            System.gc()
        }

        SmoothVolumeHandler.onStateChange()

        if (before.graphicsState != config.graphicsState) {
            if (before.graphicsState == GraphicsState.DEFAULT) {
                OptionHolder.copyOptions(minecraft.options)
            }

            OptionHolder.applyOptions(minecraft.options, config.graphicsState)
        }

        // The FOCUSED config doesn't have the user's actual vsync preference sadly ...
        val enableVsync = if (current != PowerState.FOCUSED) config.enableVsync else minecraft.options.vsync

        if (enableVsync != before.enableVsync) {
            // 1.8.9 doesn't re-apply vsync every frame like modern Minecraft does,
            // so we apply it directly here instead of overriding a per-frame read.
            try {
                Display.setVSyncEnabled(enableVsync)
            } catch (e: OpenGLException) {
                Logging.LOGGER.warn("Failed to apply vsync preference!", e)
            }
        }
    }

    private fun checkForStateChanges() {
        val window = window ?: return

        if (Minecraft.getInstance().isSameThread) {
            checkForStateChanges(window)
        } else {
            // Schedule check for the beginning of the next frame
            Threads.runOnMainThread { checkForStateChanges(window) }
        }
    }

    private fun checkForStateChanges(window: WindowObserver) {
        val batteryTracking = DynamicFPSConfig.INSTANCE.batteryTracker

        val current = when {
            isDisabled() -> PowerState.FOCUSED

            isForcingLowFPS -> PowerState.UNFOCUSED

            window.isFocused -> when {
                IdleHandler.isIdle() -> PowerState.ABANDONED
                batteryTracking.enabled && batteryTracking.switchStates && BatteryTracker.status == State.DISCHARGING -> PowerState.UNPLUGGED
                else -> PowerState.FOCUSED
            }

            window.isHovered -> PowerState.HOVERED

            !window.isIconified -> PowerState.UNFOCUSED

            else -> PowerState.INVISIBLE
        }

        if (state != current) {
            val previous = state
            state = current

            handleStateChange(previous, current)
        }
    }
}
