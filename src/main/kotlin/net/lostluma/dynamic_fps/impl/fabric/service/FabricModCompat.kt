package net.lostluma.dynamic_fps.impl.fabric.service

import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import net.fabricmc.loader.api.metadata.CustomValue
import net.lostluma.dynamic_fps.impl.fabric.Constants

class FabricModCompat : ModCompat {
    // FREX is for modern.
    override val isDisabled = false

    override val disableOverlayOptimization = FabricLoader.getInstance().allMods.any(::disablesOverlayOptimization)

    private fun disablesOverlayOptimization(mod: ModContainer): Boolean {
        val root = mod.metadata.getCustomValue(Constants.MOD_ID)

        if (root == null || root.type != CustomValue.CvType.OBJECT) {
            return false
        }

        val value = root.asObject.get("optimized_overlay")
        return value != null && value.type == CustomValue.CvType.BOOLEAN && !value.asBoolean
    }
}
