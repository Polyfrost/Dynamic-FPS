package net.lostluma.dynamic_fps.impl.fabric.feature.battery

import net.lostluma.dynamic_fps.impl.fabric.util.Components
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class BatteryToast private constructor(title: Component, icon: ResourceLocation) : BaseToast(title, Components.literal(""), icon) {
    override fun onFirstRender() {
        if (this === queuedToast) {
            queuedToast = null
        }

        // Initialize when first rendering so the battery percentage is mostly up-to-date
        description = Components.translatable("toast", "battery_charge", BatteryTracker.charge)
    }

    companion object {
        private var queuedToast: BatteryToast? = null

        /**
         * Queue some information to be shown as a toast.
         * If an older toast of the same type is already queued its information will be replaced.
         */
        fun queueToast(title: Component, icon: ResourceLocation) {
            val queued = queuedToast

            if (queued != null) {
                queued.title = title
                queued.icon = icon
            } else {
                val toast = BatteryToast(title, icon)
                queuedToast = toast
                ToastQueue.add(toast)
            }
        }
    }
}
