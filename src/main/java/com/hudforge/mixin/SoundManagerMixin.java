package com.hudforge.mixin;

import com.hudforge.Sounds;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Intercepta los sonidos de ataque del jugador para cambiarlos por los que elijas en el menú. */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void hudforge$attackSounds(SoundInstance sound, CallbackInfo ci) {
        if (Sounds.replaceAttack(sound, (SoundManager) (Object) this)) ci.cancel();
    }
}
