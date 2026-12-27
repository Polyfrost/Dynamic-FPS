package net.lostluma.dynamic_fps.impl.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import paulscode.sound.SoundSystem;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @ModifyExpressionValue(method = "getVolume(Lnet/minecraft/sounds/SoundSource;)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getSoundCategoryVolume(Lnet/minecraft/sounds/SoundSource;)F"))
    private float dynamic_fps$multiplyVolume(float volume, SoundSource source) {
        return volume * SmoothVolumeHandler.volumeMultiplier(source);
    }

    /**
     * The game would also pause and resume sounds that ended shortly before, which plays them again.
     */
    @WrapWithCondition(method = {"pause", "resume"}, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundEngine$System;pause(Ljava/lang/String;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundEngine$System;play(Ljava/lang/String;)V")
    })
    private boolean dynamic_fps$skipFinishedSounds(@Coerce SoundSystem system, String channel) {
        return system.playing(channel);
    }
}
