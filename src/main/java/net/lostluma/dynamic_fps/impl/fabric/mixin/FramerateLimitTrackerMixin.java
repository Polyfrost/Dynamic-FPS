package net.lostluma.dynamic_fps.impl.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.lostluma.dynamic_fps.impl.fabric.Constants;
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.PowerState;
import net.lostluma.dynamic_fps.impl.fabric.config.DynamicFPSConfig;
import net.lostluma.dynamic_fps.impl.fabric.config.option.IdleCondition;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 1.8.9's frame rate limit is computed by a single Minecraft.getFramerateLimit() call
 * (used directly for Display.sync), unlike the modern multi-method FramerateLimitTracker.
 */
@Mixin(Minecraft.class)
public class FramerateLimitTrackerMixin {
    // runs after other mods that change the limit, such as PolyPlus on its main menu, so they can't raise it again
    @ModifyReturnValue(method = "getFramerateLimit", at = @At("RETURN"), order = 1100)
    private int dynamic_fps$getFramerateLimit(int original) {
        int focusedLimit = dynamic_fps$focusedLimit(original);

        if (DynamicFPSMod.powerState() == PowerState.FOCUSED) {
            return focusedLimit;
        }

        // Instruct Minecraft to render a minimum of 15 FPS
        // Going lower here makes resuming again feel sluggish
        int throttledLimit = Math.max(DynamicFPSMod.targetFrameRate(), Constants.MIN_FRAME_RATE_LIMIT);

        // Display.sync doesn't limit the frame rate at all for 0 and below
        return focusedLimit > 0 ? Math.min(throttledLimit, focusedLimit) : throttledLimit;
    }

    @Unique
    private int dynamic_fps$focusedLimit(int original) {
        Minecraft minecraft = (Minecraft) (Object) this;

        if (minecraft.level != null) {
            return original;
        }

        if (DynamicFPSConfig.INSTANCE.getUncapMenuFrameRate()) {
            if (minecraft.options.vsync) {
                return Constants.NO_FRAME_RATE_LIMIT;
            }

            // Even though the option "uncaps" the frame rate the limit is 250 FPS.
            // Since otherwise this will just cause coil whine with no real benefit
            return Math.min(minecraft.options.fpsLimit, Constants.NO_FRAME_RATE_LIMIT - 10);
        }

        if (DynamicFPSConfig.INSTANCE.getIdle().getCondition() != IdleCondition.VANILLA) {
            return Constants.TITLE_FRAME_RATE_LIMIT;
        }

        return original;
    }
}
