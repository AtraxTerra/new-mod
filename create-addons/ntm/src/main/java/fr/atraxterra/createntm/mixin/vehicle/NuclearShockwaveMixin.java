package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.NuclearShockwave;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** The wave looks at every entity in its way: from where the vehicle is, not from its blocks. */
@Mixin(value = NuclearShockwave.class, remap = false)
public abstract class NuclearShockwaveMixin {
    @WrapMethod(method = "sweep(Lnet/minecraft/world/level/Level;DDDDF)V")
    private static void createntm$outside(Level level, double x, double y, double z, double radius, float peak, Operation<Void> original) {
        VehicleBlasts.outside(level, new Vec3(x, y, z), at -> original.call(level, at.x, at.y, at.z, radius, peak));
    }
}
