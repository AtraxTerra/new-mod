package fr.atraxterra.ondedechoc.mixin;

import fr.atraxterra.ondedechoc.compat.Ntm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * L'air que Leafia aspire autour d'une sphere : de grands carres presque transparents, qui
 * trouent ce qu'on dessine derriere eux. Le joueur, lui, reste aspire.
 */
@Pseudo
@Mixin(targets = "com.leafia.client.render.DfcClientEffects", remap = false)
public abstract class LeafiaVacuumMixin {

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/leafia/client/render/DfcClientEffects;add(Lnet/minecraft/client/particle/Particle;)V"), require = 0)
    private static void ondedechoc$vacuum(Particle particle) {
        if (!Ntm.drawsEnergy()) {
            Minecraft.getInstance().particleEngine.add(particle);
        }
    }
}
