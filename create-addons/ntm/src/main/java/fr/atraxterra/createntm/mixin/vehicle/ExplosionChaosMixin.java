package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.ExplosionChaos;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/** Fire on the blocks of the level and of the vehicles; gas and lift for the entities where they are. */
@Mixin(value = ExplosionChaos.class, remap = false)
public abstract class ExplosionChaosMixin {
    @WrapMethod(method = {"igniteFlammableBlocks", "igniteAllBlocks"})
    private static void createntm$everywhere(ServerLevel level, int x, int y, int z, int bound, Operation<Void> original) {
        VehicleBlasts.everywhere(level, new BlockPos(x, y, z), bound, at -> original.call(level, at.getX(), at.getY(), at.getZ(), bound));
    }

    @WrapMethod(method = "move")
    private static void createntm$outside(Level level, BlockPos center, int radius, int a, int b, int c, Operation<Void> original) {
        VehicleBlasts.outside(level, center, at -> original.call(level, at, radius, a, b, c));
    }

    @WrapMethod(method = {"pinkCloud", "chlorine", "poison"})
    private static void createntm$outside(Level level, double x, double y, double z, double range, Operation<Void> original) {
        VehicleBlasts.outside(level, new Vec3(x, y, z), at -> original.call(level, at.x, at.y, at.z, range));
    }
}
