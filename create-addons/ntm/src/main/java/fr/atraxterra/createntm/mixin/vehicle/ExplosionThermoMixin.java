package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.ExplosionThermo;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** Frost and heat take the blocks of the level and of the vehicles, and the entities where they are. */
@Mixin(value = ExplosionThermo.class, remap = false)
public abstract class ExplosionThermoMixin {
    @WrapMethod(method = {"freeze", "scorch"})
    private static void createntm$everywhere(Level level, BlockPos center, int strength, Operation<Void> original) {
        VehicleBlasts.everywhere(level, center, strength * 2, at -> original.call(level, at, strength));
    }

    @WrapMethod(method = {"freezer", "setEntitiesOnFire"})
    private static void createntm$outside(Level level, BlockPos center, int radius, Operation<Void> original) {
        VehicleBlasts.outside(level, center, at -> original.call(level, at, radius));
    }
}
