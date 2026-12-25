package net.lostluma.dynamic_fps.impl.fabric.mixin;

import java.util.List;
import java.util.Locale;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.PowerState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
public class DebugEntryFpsMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    /**
     * Add extra information to the FPS debug line when not focused.
     */
    @Inject(method = "getGameInfo", at = @At("RETURN"))
    private void dynamic_fps$getGameInfo(CallbackInfoReturnable<List<String>> callbackInfo) {
        PowerState state = DynamicFPSMod.powerState();

        if (state == PowerState.FOCUSED) {
            return;
        }

        List<String> list = callbackInfo.getReturnValue();
        int index = list.indexOf(this.minecraft.fpsDebugInfo);

        if (index < 0) {
            return;
        }

        int target = DynamicFPSMod.targetFrameRate();

        StringBuilder extra = new StringBuilder();
        extra.append("§c (");

        // When running below the actual target frame rate
        // Add rT (real Target) with the actual frame rate
        if (target < 15) {
            extra.append("rT: ");
            extra.append(target);
            extra.append(" ");
        }

        // Show which non-default power state is in effect
        extra.append("P: ");
        extra.append(state.toString().toLowerCase(Locale.ROOT));

        extra.append(")§r");
        list.set(index, list.get(index) + extra);
    }
}
