package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.entity.logic.NukeExplosionMK3Entity;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The same as {@link NukeExplosionMK5EntityMixin} for the bombs of schrabidium and the like. */
@Mixin(value = NukeExplosionMK3Entity.class, remap = false)
public abstract class NukeExplosionMK3EntityMixin {
    @Shadow
    public int destructionRange;

    @Inject(method = "arm", at = @At("TAIL"))
    private void createntm$engulfVehicles(ServerLevel server, CallbackInfo ci) {
        NukeExplosionMK3Entity bomb = (NukeExplosionMK3Entity) (Object) this;
        VehicleBlasts.engulf(server, bomb.position(), this.destructionRange, bomb);
    }
}
