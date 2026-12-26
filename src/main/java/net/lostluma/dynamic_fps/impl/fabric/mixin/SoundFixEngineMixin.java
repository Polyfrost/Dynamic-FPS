package net.lostluma.dynamic_fps.impl.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler;
import net.minecraft.sounds.SoundSource;
import org.polyfrost.lint.annotations.AllowInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * SoundFix replaces the sound engine, so the mixins to Minecraft's own one don't apply with it.
 */
@Pseudo
@Mixin(targets = "io.github.moehreag.soundfix.sounds.SoundEngine", remap = false)
public class SoundFixEngineMixin {
    // SoundFix caps the volume after it applies the category's, so loud sounds such as thunder need the multiplier later
    @AllowInjector.CancellableInject(reason = "@ModifyReturnValue has no @Desc, the only selector for this overload that gets remapped")
    @Inject(target = @Desc(value = "calculateVolume", args = {float.class, SoundSource.class}, ret = float.class), at = @At("RETURN"), cancellable = true)
    private void dynamic_fps$multiplyVolume(float soundVolume, SoundSource source, CallbackInfoReturnable<Float> callbackInfo) {
        if (source != SoundSource.MASTER) {
            callbackInfo.setReturnValue(callbackInfo.getReturnValueF() * SmoothVolumeHandler.volumeMultiplier(source));
        }
    }

    @ModifyExpressionValue(method = "loadLibrary", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getSoundCategoryVolume(Lnet/minecraft/sounds/SoundSource;)F", remap = true))
    private float dynamic_fps$multiplyMasterVolume(float volume) {
        return volume * SmoothVolumeHandler.volumeMultiplier(SoundSource.MASTER);
    }
}
