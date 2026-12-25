package net.lostluma.dynamic_fps.impl.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @ModifyExpressionValue(method = "getVolume(Lnet/minecraft/sounds/SoundSource;)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getSoundCategoryVolume(Lnet/minecraft/sounds/SoundSource;)F"))
    private float dynamic_fps$multiplyVolume(float volume, SoundSource source) {
        return volume * SmoothVolumeHandler.volumeMultiplier(source);
    }
}
