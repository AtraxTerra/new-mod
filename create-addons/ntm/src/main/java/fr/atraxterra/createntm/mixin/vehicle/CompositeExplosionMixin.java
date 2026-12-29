package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.CompositeExplosion;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** An explosion of the game with smoke and splinters added: on a vehicle, where the vehicle is. Sable makes it reach the vehicles. */
@Mixin(value = CompositeExplosion.class, remap = false)
public abstract class CompositeExplosionMixin {
    @WrapMethod(method = "detonate(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;DDDFZI)V")
    private static void createntm$outside(Level level, Entity source, double x, double y, double z, float strength, boolean fire, int dressing,
        Operation<Void> original) {
        VehicleBlasts.outside(level, new Vec3(x, y, z), at -> original.call(level, source, at.x, at.y, at.z, strength, fire, dressing));
    }
}
