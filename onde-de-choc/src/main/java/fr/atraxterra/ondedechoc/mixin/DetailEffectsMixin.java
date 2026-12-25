package fr.atraxterra.ondedechoc.mixin;

import com.hbm.client.effect.DetailEffects;
import fr.atraxterra.ondedechoc.compat.Ntm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Les explosions courantes de NTM, avec leur puissance. */
@Mixin(value = DetailEffects.class, remap = false)
public abstract class DetailEffectsMixin {

    @Inject(method = "explosionStandard", at = @At("HEAD"), cancellable = true)
    private static void ondedechoc$standard(float x, float y, float z, float size, Object blocks, long address, int count, CallbackInfo info) {
        if (Ntm.standard(x, y, z, size)) {
            info.cancel();
        }
    }

    @Inject(method = "explosionSmall", at = @At("HEAD"), cancellable = true)
    private static void ondedechoc$small(double x, double y, double z, int clouds, float cloudScale, float cloudSpeed, int debris, CallbackInfo info) {
        if (Ntm.small(x, y, z, cloudScale, cloudSpeed)) {
            info.cancel();
        }
    }
}
