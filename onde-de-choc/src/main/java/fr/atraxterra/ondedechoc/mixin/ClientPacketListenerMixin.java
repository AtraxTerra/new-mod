package fr.atraxterra.ondedechoc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.fx.Blast;
import fr.atraxterra.ondedechoc.render.Fire;
import fr.atraxterra.ondedechoc.render.Renderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Les explosions du jeu, dont NTM se sert pour ses reacteurs, ses cuves et ses barils. Les
 * souffles qui ne sont pas des explosions (charge de vent, masse) gardent leurs particules.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Unique
    private static boolean ondedechoc$ours(ClientboundExplodePacket packet) {
        ParticleOptions particle = packet.explosionParticle();
        return Settings.on(Settings.VANILLA) && Renderer.works() && (particle == ParticleTypes.EXPLOSION || particle == ParticleTypes.EXPLOSION_EMITTER);
    }

    @WrapOperation(method = "handleExplosion", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private void ondedechoc$blast(ClientLevel level, ParticleOptions particle, double x, double y, double z, double a, double b, double c,
                                  Operation<Void> original, @Local(argsOnly = true) ClientboundExplodePacket packet) {
        if (ondedechoc$ours(packet)) {
            Blast.start(level, x, y, z, packet.radius() * 1.15f, Fire.PLAIN);
        } else {
            original.call(level, particle, x, y, z, a, b, c);
        }
    }

    @WrapOperation(method = "handleExplosion", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;trackExplosionEffects(Lnet/minecraft/world/phys/Vec3;FILnet/minecraft/util/random/WeightedList;)V"))
    private void ondedechoc$smoke(ClientLevel level, Vec3 center, float radius, int blocks, WeightedList<?> particles,
                                  Operation<Void> original, @Local(argsOnly = true) ClientboundExplodePacket packet) {
        if (!ondedechoc$ours(packet)) {
            original.call(level, center, radius, blocks, particles);
        }
    }
}
