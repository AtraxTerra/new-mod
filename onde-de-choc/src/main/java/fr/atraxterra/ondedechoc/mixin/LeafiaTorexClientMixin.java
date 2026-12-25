package fr.atraxterra.ondedechoc.mixin;

import fr.atraxterra.ondedechoc.client.Sounds;
import fr.atraxterra.ondedechoc.compat.Ntm;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Le bruit, la secousse et le souffle de Leafia : l'addon les rejoue quand sa propre onde arrive. */
@Pseudo
@Mixin(targets = "com.leafia.client.render.LeafiaTorexClient", remap = false)
public abstract class LeafiaTorexClientMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private static void ondedechoc$arrival(@Coerce Entity torex, CallbackInfo info) {
        if (Sounds.on() && Ntm.takes(torex)) {
            info.cancel();
        }
    }
}
