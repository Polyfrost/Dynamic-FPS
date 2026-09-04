package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.feature.battery.BaseToast;
import net.lostluma.dynamic_fps.impl.fabric.util.HudInfoRenderer;
import net.minecraft.client.gui.GameGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameGui.class)
public class HudMixin {
	@Inject(method = "render", at = @At("RETURN"))
	private void render(float tickDelta, CallbackInfo callbackInfo) {
		GameGui hud = (GameGui) (Object) this;

		HudInfoRenderer.renderInfo(hud);
		BaseToast.render(hud);
	}
}
