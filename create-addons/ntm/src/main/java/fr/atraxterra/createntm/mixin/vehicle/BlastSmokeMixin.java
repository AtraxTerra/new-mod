package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.BlastSmoke;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** The same as {@link ExplosionCreatorMixin} for the smoke. */
@Mixin(value = BlastSmoke.class, remap = false)
public abstract class BlastSmokeMixin {
    @WrapMethod(method = {"shock", "flameRing"})
    private static void createntm$outside(Level level, double x, double y, double z, int count, double strength, Operation<Void> original) {
        Vec3 at = VehicleBlasts.inLevel(level, x, y, z);
        original.call(level, at.x, at.y, at.z, count, strength);
    }

    @WrapMethod(method = {"radial", "foam", "cloud"})
    private static void createntm$outside(Level level, double x, double y, double z, int count, Operation<Void> original) {
        Vec3 at = VehicleBlasts.inLevel(level, x, y, z);
        original.call(level, at.x, at.y, at.z, count);
    }
}
