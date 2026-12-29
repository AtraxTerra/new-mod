package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.ExplosionNukeCustom;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** The bomb of one's own making, on a vehicle. */
@Mixin(value = ExplosionNukeCustom.class, remap = false)
public abstract class ExplosionNukeCustomMixin {
    @WrapMethod(method = "explodeCustom")
    private static void createntm$outside(Level level, double x, double y, double z, float tnt, float nuke, float hydro, float amat, float dirty,
        float schrab, float euph, Operation<Void> original) {
        Vec3 at = VehicleBlasts.inLevel(level, x, y, z);
        original.call(level, at.x, at.y, at.z, tnt, nuke, hydro, amat, dirty, schrab, euph);
    }
}
