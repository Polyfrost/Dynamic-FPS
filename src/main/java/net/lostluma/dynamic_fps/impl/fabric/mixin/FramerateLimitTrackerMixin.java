package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.Constants;
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.PowerState;
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.option.IdleCondition;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.8.9's frame rate limit is computed by a single Minecraft.getFramerateLimit() call
 * (used directly for Display.sync), unlike the modern multi-method FramerateLimitTracker.
 */
@Mixin(Minecraft.class)
public class FramerateLimitTrackerMixin {
    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void dynamic_fps$getFramerateLimit(CallbackInfoReturnable<Integer> callbackInfo) {
        Minecraft minecraft = (Minecraft) (Object) this;
        PowerState state = DynamicFPSMod.powerState();

        if (state != PowerState.FOCUSED) {
            // Instruct Minecraft to render a minimum of 15 FPS
            // Going lower here makes resuming again feel sluggish
            callbackInfo.setReturnValue(Math.max(DynamicFPSMod.targetFrameRate(), Constants.MIN_FRAME_RATE_LIMIT));
            return;
        }

        if (minecraft.level != null) {
            // Leave the vanilla-computed limit (minecraft.options.fpsLimit) in place
            return;
        }

        if (DynamicFPSConfig.INSTANCE.getUncapMenuFrameRate()) {
            if (minecraft.options.vsync) {
                callbackInfo.setReturnValue(Constants.NO_FRAME_RATE_LIMIT);
            } else {
                // Even though the option "uncaps" the frame rate the limit is 250 FPS.
                // Since otherwise this will just cause coil whine with no real benefit
                callbackInfo.setReturnValue(Math.min(minecraft.options.fpsLimit, Constants.NO_FRAME_RATE_LIMIT - 10));
            }
        } else if (DynamicFPSConfig.INSTANCE.getIdle().getCondition() != IdleCondition.VANILLA) {
            callbackInfo.setReturnValue(Constants.TITLE_FRAME_RATE_LIMIT);
        }
    }
}
