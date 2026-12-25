package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker;
import net.lostluma.dynamic_fps.impl.fabric.feature.state.IdleHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void dynamic_fps$setScreen(@Nullable Screen screen, CallbackInfo callbackInfo) {
        IdleHandler.onActivity();
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void dynamic_fps$onInit(CallbackInfo callbackInfo) {
        DynamicFPSMod.init();
        DynamicFPSMod.setWindow();
    }

    @Inject(method = "shutdown", at = @At("HEAD"))
    private void dynamic_fps$shutdown(CallbackInfo callbackInfo) {
        BatteryTracker.close();
    }
}
