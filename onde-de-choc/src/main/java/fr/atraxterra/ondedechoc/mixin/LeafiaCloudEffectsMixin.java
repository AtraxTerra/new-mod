package fr.atraxterra.ondedechoc.mixin;

import fr.atraxterra.ondedechoc.compat.Ntm;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Les particules dont Leafia entoure ses spheres ; rien d'autre ne passe par la. */
@Pseudo
@Mixin(targets = "com.leafia.client.DfcCloudEffects", remap = false)
public abstract class LeafiaCloudEffectsMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private static void ondedechoc$particles(@Coerce Object cloud, CallbackInfo info) {
        if (cloud instanceof Entity entity && Ntm.takes(entity)) {
            info.cancel();
        }
    }
}
