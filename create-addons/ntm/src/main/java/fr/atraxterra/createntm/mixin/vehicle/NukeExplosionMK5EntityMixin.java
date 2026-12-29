package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.entity.logic.NukeExplosionMK5Entity;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A nuclear bomb digs its crater in the level only: a vehicle over it was left in the air. */
@Mixin(value = NukeExplosionMK5Entity.class, remap = false)
public abstract class NukeExplosionMK5EntityMixin {
    @Shadow
    private int radius;

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lcom/hbm/api/explosion/NukeDetonations;detonated(Lnet/minecraft/server/level/ServerLevel;DDF)V"))
    private void createntm$engulfVehicles(CallbackInfo ci) {
        NukeExplosionMK5Entity bomb = (NukeExplosionMK5Entity) (Object) this;
        VehicleBlasts.engulf((ServerLevel) bomb.level(), bomb.position(), this.radius, bomb);
    }
}
