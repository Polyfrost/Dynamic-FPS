package net.lostluma.dynamic_fps.impl.fabric.mixin;

import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SoundManager.class)
public class SoundManagerMixin {
    @ModifyVariable(method = "updateSourceVolume", at = @At("HEAD"), argsOnly = true)
    private float dynamic_fps$multiplyVolume(float volume, SoundSource source) {
        return volume * SmoothVolumeHandler.volumeMultiplier(source);
    }
}
