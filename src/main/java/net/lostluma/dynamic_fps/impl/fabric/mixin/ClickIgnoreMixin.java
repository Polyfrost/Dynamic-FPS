package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.feature.state.ClickIgnoreHandler;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public class ClickIgnoreMixin {
    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private static void dynamic_fps$click(int keyCode, CallbackInfo callbackInfo) {
        if (keyCode < 0 && ClickIgnoreHandler.shouldIgnoreClick()) {
            callbackInfo.cancel();
        }
    }
}
