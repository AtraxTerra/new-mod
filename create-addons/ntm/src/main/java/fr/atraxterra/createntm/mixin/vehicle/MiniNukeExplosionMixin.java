package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.MiniNukeExplosion;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** A small nuclear bomb on a vehicle goes off where the vehicle is: cloud, blast, wave and fallout. */
@Mixin(value = MiniNukeExplosion.class, remap = false)
public abstract class MiniNukeExplosionMixin {
    @WrapMethod(method = "detonate")
    private void createntm$outside(Level level, double x, double y, double z, Operation<Void> original) {
        VehicleBlasts.outside(level, new Vec3(x, y, z), at -> original.call(level, at.x, at.y, at.z));
    }
}
