package net.lostluma.dynamic_fps.impl.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * SoundFix replaces the sound engine, so the mixins to Minecraft's own one don't apply with it.
 */
@Pseudo
@Mixin(targets = "io.github.moehreag.soundfix.sounds.SoundEngine", remap = false)
public class SoundFixEngineMixin {
    @ModifyExpressionValue(method = "getVolume", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getSoundCategoryVolume(Lnet/minecraft/sounds/SoundSource;)F", remap = true))
    private float dynamic_fps$multiplyVolume(float volume, SoundSource source) {
        return volume * SmoothVolumeHandler.volumeMultiplier(source);
    }

    @ModifyExpressionValue(method = "loadLibrary", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getSoundCategoryVolume(Lnet/minecraft/sounds/SoundSource;)F", remap = true))
    private float dynamic_fps$multiplyMasterVolume(float volume) {
        return volume * SmoothVolumeHandler.volumeMultiplier(SoundSource.MASTER);
    }
}
