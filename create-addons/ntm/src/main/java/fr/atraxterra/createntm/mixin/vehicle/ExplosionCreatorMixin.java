package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.particle.helper.ExplosionCreator;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** The fire and the smoke of a bomb on a vehicle are shown where the vehicle is: nobody looks at its blocks. */
@Mixin(value = ExplosionCreator.class, remap = false)
public abstract class ExplosionCreatorMixin {
    @WrapMethod(method = {"composeEffectSmall", "composeEffectStandard", "composeEffectLarge"})
    private static void createntm$outside(Level level, double x, double y, double z, Operation<Void> original) {
        Vec3 at = VehicleBlasts.inLevel(level, x, y, z);
        original.call(level, at.x, at.y, at.z);
    }

    @WrapMethod(method = "composeEffectRBMKMush")
    private static void createntm$outside(Level level, double x, double y, double z, float scale, Operation<Void> original) {
        Vec3 at = VehicleBlasts.inLevel(level, x, y, z);
        original.call(level, at.x, at.y, at.z, scale);
    }
}
