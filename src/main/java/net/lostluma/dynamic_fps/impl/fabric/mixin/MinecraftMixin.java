package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.DynamicFPSMod;
import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BatteryTracker;
import net.lostluma.dynamic_fps.impl.fabric.feature.state.IdleHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "openScreen", at = @At("HEAD"))
	private void setScreen(Screen screen, CallbackInfo callbackInfo) {
		IdleHandler.onActivity();
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void onInit(CallbackInfo callbackInfo) {
		DynamicFPSMod.init();
		DynamicFPSMod.setWindow();
	}

	@Inject(method = "shutdown", at = @At("HEAD"))
	private void shutdown(CallbackInfo callbackInfo) {
		BatteryTracker.close();
	}
}
