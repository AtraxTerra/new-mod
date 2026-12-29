package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.particle.helper.ExplosionSmallCreator;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** The same as {@link ExplosionCreatorMixin} for the small ones. */
@Mixin(value = ExplosionSmallCreator.class, remap = false)
public abstract class ExplosionSmallCreatorMixin {
    @WrapMethod(method = "composeEffect")
    private static void createntm$outside(Level level, double x, double y, double z, int clouds, float scale, float speed, Operation<Void> original) {
        Vec3 at = VehicleBlasts.inLevel(level, x, y, z);
        original.call(level, at.x, at.y, at.z, clouds, scale, speed);
    }
}
