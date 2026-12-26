package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.config.option.GraphicsState;
import net.lostluma.dynamic_fps.impl.fabric.feature.state.OptionHolder;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class OptionsMixin {
    /**
     * Restore the user's graphics settings while saving, so the reduced ones don't end up in the options file.
     */
    @Inject(method = "save", at = @At("HEAD"))
    private void dynamic_fps$restoreGraphics(CallbackInfo callbackInfo) {
        if (DynamicFPSMod.graphicsState() != GraphicsState.DEFAULT) {
            OptionHolder.copyChanges((Options) (Object) this, DynamicFPSMod.graphicsState());
            OptionHolder.applyOptions((Options) (Object) this, GraphicsState.DEFAULT);
        }
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void dynamic_fps$reduceGraphics(CallbackInfo callbackInfo) {
        if (DynamicFPSMod.graphicsState() != GraphicsState.DEFAULT) {
            OptionHolder.applyOptions((Options) (Object) this, DynamicFPSMod.graphicsState());
        }
    }
}
