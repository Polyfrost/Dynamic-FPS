package net.lostluma.dynamic_fps.impl.fabric.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker;
import net.lostluma.dynamic_fps.impl.fabric.feature.state.IdleHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ToastGui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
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

    /**
     * Skip drawing frames to go below the minimum frame rate of the game loop. The last frame stays on screen.
     */
    @WrapWithCondition(method = "runGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(FJ)V"))
    private boolean dynamic_fps$skipFrame(GameRenderer renderer, float tickDelta, long startTime) {
        return DynamicFPSMod.checkForRender();
    }

    @WrapWithCondition(method = "runGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;renderProfilerChart(J)V"))
    private boolean dynamic_fps$skipProfilerChart(Minecraft minecraft, long tickTime) {
        return DynamicFPSMod.renderedCurrentFrame();
    }

    @WrapWithCondition(method = "runGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/ToastGui;render()V"))
    private boolean dynamic_fps$skipToast(ToastGui toast) {
        return DynamicFPSMod.renderedCurrentFrame();
    }

    @Inject(method = "onResolutionChanged", at = @At("RETURN"))
    private void dynamic_fps$redrawAfterResize(CallbackInfo callbackInfo) {
        DynamicFPSMod.onFramebufferCleared();
    }

    @Inject(method = "shutdown", at = @At("HEAD"))
    private void dynamic_fps$shutdown(CallbackInfo callbackInfo) {
        BatteryTracker.close();
    }
}
