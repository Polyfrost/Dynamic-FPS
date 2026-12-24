package net.lostluma.dynamic_fps.impl.fabric.feature.battery

import java.io.IOException
import java.time.Duration
import net.lostluma.battery.api.Manager
import net.lostluma.battery.api.MultiBatteryView
import net.lostluma.battery.api.State
import net.lostluma.battery.api.exception.LibraryLoadError
import net.lostluma.battery.api.exception.NetworkError
import net.lostluma.battery.api.util.Library
import net.lostluma.battery.api.util.Testing
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig
import net.lostluma.dynamic_fps.impl.fabric.service.Services
import net.lostluma.dynamic_fps.impl.fabric.util.Components
import net.lostluma.dynamic_fps.impl.fabric.util.Logging
import net.lostluma.dynamic_fps.impl.fabric.util.Threads

object BatteryTracker {
    private var readInitialData = false

    @Volatile
    var charge = 0
        private set

    @Volatile
    var status = State.UNKNOWN
        private set

    private var manager: Manager? = null
    private var view: MultiBatteryView? = null

    private var updateThread: Thread? = null
    private val updateInterval = Duration.ofSeconds(15)

    val hasBatteries: Boolean
        get() = view != null

    val isFeatureEnabled: Boolean
        get() = DynamicFPSConfig.INSTANCE.batteryTracker.enabled

    fun init() {
        // Close previous manager to free up
        // Any underlying, active resources.
        val previous = manager

        if (previous != null) {
            previous.close()

            view = null
            manager = null
        }

        if (!isFeatureEnabled) {
            return
        }

        customizeInstallation()

        val created = createManager() ?: return
        view = getSystemBatteryView(created)

        if (view == null) {
            created.close()
        } else {
            manager = created // Keep around to allow updating batteries

            if (updateThread == null) {
                updateThread = Threads.create("refresh-battery", ::updateBatteries)
            }
        }
    }

    @JvmStatic
    fun close() {
        updateThread?.interrupt()
    }

    private fun updateState(view: MultiBatteryView) {
        var changed = false

        val newStatus = view.state()
        val newCharge = Math.round(view.stateOfCharge().percent())

        val oldStatus = status
        val oldCharge = charge

        if (readInitialData && oldCharge != newCharge) {
            changed = true
            Threads.runOnMainThread { DynamicFPSMod.onBatteryChargeChanged(oldCharge, newCharge) }
        }

        if (readInitialData && oldStatus != newStatus) {
            changed = true
            Threads.runOnMainThread { DynamicFPSMod.onBatteryStatusChanged(oldStatus, newStatus) }
        }

        charge = newCharge
        status = newStatus

        if (!readInitialData || changed) {
            readInitialData = true
            // Unplugged state may have toggled
            DynamicFPSMod.onStatusChanged(false)
        }
    }

    private fun updateBatteries() {
        var active = true

        while (active) {
            val view = view

            if (view != null) {
                try {
                    view.update()
                } catch (e: IOException) {
                    Logging.LOGGER.warn("Failed to update batteries!", e)
                }

                updateState(view)
            }

            try {
                Thread.sleep(updateInterval)
            } catch (_: InterruptedException) {
                active = false
                Thread.currentThread().interrupt()
            }
        }

        manager?.close()
    }

    private fun customizeInstallation() {
        Library.setCacheDir(Services.PLATFORM.cacheDir)
        Library.setAllowDownloads(DynamicFPSConfig.INSTANCE.downloadNatives)
    }

    private fun createManager(): Manager? {
        try {
            return if (DynamicFPSConfig.INSTANCE.mockBatteryData) Testing.mockManager() else Manager.create()
        } catch (e: IOException) {
            Logging.LOGGER.warn("Failed to create battery manager!", e)
        } catch (_: NetworkError) {
            showUnavailable("http_error")
        } catch (_: LibraryLoadError) {
            // No native backend library is available for this OS or platform
            showUnavailable(if (DynamicFPSConfig.INSTANCE.downloadNatives) "no_support" else "no_library")
        }

        return null
    }

    private fun showUnavailable(reason: String) {
        Logging.LOGGER.warn("Battery tracker feature unavailable!")
        Threads.runOnMainThread { ToastQueue.add(ErrorToast(Components.translatable("toast", reason))) }
    }

    private fun getSystemBatteryView(manager: Manager): MultiBatteryView? {
        try {
            return manager.view().orElse(null)
        } catch (e: IOException) {
            Logging.LOGGER.warn("Failed to query system batteries!", e)
            return null
        }
    }
}
