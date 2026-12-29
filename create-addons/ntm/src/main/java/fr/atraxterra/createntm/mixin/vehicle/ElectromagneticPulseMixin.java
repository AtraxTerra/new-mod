package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.ElectromagneticPulse;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** A pulse empties the machines of the level and of the vehicles. */
@Mixin(value = ElectromagneticPulse.class, remap = false)
public abstract class ElectromagneticPulseMixin {
    @WrapMethod(method = "sphere")
    private static void createntm$everywhere(Level level, BlockPos centre, int radius, Operation<Void> original) {
        VehicleBlasts.everywhere(level, centre, radius, at -> original.call(level, at, radius));
    }
}
