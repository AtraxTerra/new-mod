package fr.atraxterra.ondedechoc.mixin;

import com.hbm.client.ClientEffects;
import com.hbm.particle.HbmEffectNT;
import fr.atraxterra.ondedechoc.compat.Ntm;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Les effets nommes de NTM : seules ses explosions sont reprises, le reste passe. */
@Mixin(value = ClientEffects.class, remap = false)
public abstract class ClientEffectsMixin {

    @Inject(method = "spawn(Lcom/hbm/particle/HbmEffectNT;Lnet/minecraft/world/level/Level;DDDF)V", at = @At("HEAD"), cancellable = true)
    private static void ondedechoc$spawn(HbmEffectNT effect, Level level, double x, double y, double z, float scale, CallbackInfo info) {
        if (Ntm.effect(effect, level, x, y, z, scale)) {
            info.cancel();
        }
    }
}
