package fr.atraxterra.ondedechoc.mixin;

import com.hbm.entity.effect.NukeTorexEntity;
import fr.atraxterra.ondedechoc.compat.Ntm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le champignon de Leafia : sa simulation s'arrete la quand l'addon le dessine. */
@Pseudo
@Mixin(targets = "com.leafia.entity.effect.LeafiaTorexEntity", remap = false)
public abstract class LeafiaTorexMixin {

    @Inject(method = "simulateTick(Z)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void ondedechoc$simulate(boolean live, CallbackInfo info) {
        if (Ntm.leafia((NukeTorexEntity) (Object) this, live)) {
            info.cancel();
        }
    }
}
