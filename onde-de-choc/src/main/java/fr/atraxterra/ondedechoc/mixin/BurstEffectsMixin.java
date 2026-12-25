package fr.atraxterra.ondedechoc.mixin;

import com.hbm.client.effect.BurstEffects;
import fr.atraxterra.ondedechoc.compat.Ntm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Les ogives de poche et les charges d'antimatiere. */
@Mixin(value = BurstEffects.class, remap = false)
public abstract class BurstEffectsMixin {

    @Inject(method = "mukeFull", at = @At("HEAD"), cancellable = true)
    private static void ondedechoc$full(double x, double y, double z, boolean balefire, CallbackInfo info) {
        if (Ntm.muke(x, y, z, 0.22f, balefire)) {
            info.cancel();
        }
    }

    @Inject(method = "mukeTiny", at = @At("HEAD"), cancellable = true)
    private static void ondedechoc$tiny(double x, double y, double z, CallbackInfo info) {
        if (Ntm.muke(x, y, z, 0.10f, false)) {
            info.cancel();
        }
    }

    @Inject(method = "amatFlash", at = @At("HEAD"), cancellable = true)
    private static void ondedechoc$antimatter(double x, double y, double z, float scale, CallbackInfo info) {
        if (Ntm.antimatter(x, y, z, scale)) {
            info.cancel();
        }
    }
}
