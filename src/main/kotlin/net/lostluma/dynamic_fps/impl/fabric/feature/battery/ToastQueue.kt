package net.lostluma.dynamic_fps.impl.fabric.feature.battery

import java.util.ArrayDeque
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod
import net.minecraft.client.gui.Gui

object ToastQueue {
    private val queue = ArrayDeque<BaseToast>()
    private var current: BaseToast? = null

    fun add(toast: BaseToast) {
        queue.add(toast)
    }

    @JvmStatic
    fun render(hud: Gui) {
        if (!DynamicFPSMod.shouldShowToasts()) {
            return
        }

        var toast = current

        if (toast == null || toast.progress() > 1.0) {
            toast = queue.poll()
            current = toast
            toast?.show()
        }

        toast?.draw(hud)
    }
}
