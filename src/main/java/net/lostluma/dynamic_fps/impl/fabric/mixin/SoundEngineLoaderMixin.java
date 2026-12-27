package net.lostluma.dynamic_fps.impl.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.lostluma.dynamic_fps.impl.fabric.feature.volume.SmoothVolumeHandler;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The thread that starts the sound engine, which can finish while the window is already in the background.
 */
@Mixin(targets = "net.minecraft.client.sounds.SoundEngine$68627886")
public class SoundEngineLoaderMixin {
    @ModifyExpressionValue(method = "run", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getSoundCategoryVolume(Lnet/minecraft/sounds/SoundSource;)F"))
    private float dynamic_fps$multiplyMasterVolume(float volume) {
        return volume * SmoothVolumeHandler.volumeMultiplier(SoundSource.MASTER);
    }
}
