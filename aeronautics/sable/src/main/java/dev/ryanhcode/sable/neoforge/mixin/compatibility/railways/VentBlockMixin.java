package dev.ryanhcode.sable.neoforge.mixin.compatibility.railways;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * A conductor stands in the world while the vents of a sub-level are in its plot
 */
@Pseudo
@Mixin(targets = "com.railwayteam.railways.content.conductor.vent.VentBlock", remap = false)
public class VentBlockMixin {

    /**
     * The side a conductor enters by is the one it stands at in the plot
     */
    @WrapOperation(method = "teleportConductorInternal", at = @At(value = "INVOKE", target = "Lcom/railwayteam/railways/content/conductor/ConductorEntity;blockPosition()Lnet/minecraft/core/BlockPos;"))
    private BlockPos sable$conductorInPlot(@Coerce final Entity conductor, final Operation<BlockPos> original, @Local(argsOnly = true) final Level level, @Local(argsOnly = true) final BlockPos start) {
        final SubLevel subLevel = Sable.HELPER.getContaining(level, start);

        if (subLevel == null || Sable.HELPER.getContaining(level, conductor.position()) == subLevel) {
            return original.call(conductor);
        }
        return BlockPos.containing(subLevel.logicalPose().transformPositionInverse(conductor.position()));
    }

    @WrapOperation(method = "teleportConductorInternal", at = @At(value = "INVOKE", target = "Lcom/railwayteam/railways/content/conductor/ConductorEntity;teleportToForce(DDD)V"))
    private void sable$leaveInWorld(@Coerce final Entity conductor, final double x, final double y, final double z, final Operation<Void> original) {
        final Vec3 exit = Sable.HELPER.projectOutOfSubLevel(conductor.level(), new Vec3(x, y, z));
        original.call(conductor, exit.x, exit.y, exit.z);
    }

}
