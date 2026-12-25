package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.feature.battery.ToastQueue;
import net.lostluma.dynamic_fps.impl.fabric.util.HudInfoRenderer;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class HudMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void dynamic_fps$render(float tickDelta, CallbackInfo callbackInfo) {
        Gui hud = (Gui) (Object) this;

        HudInfoRenderer.renderInfo(hud);
        ToastQueue.render(hud);
    }
}
