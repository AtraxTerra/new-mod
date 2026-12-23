package dev.ryanhcode.sable.neoforge.mixin.compatibility.railways;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Lets a player who sees through a conductor use the blocks of sub-levels
 */
@Pseudo
@Mixin(targets = "com.railwayteam.railways.content.conductor.ConductorEntity", remap = false)
public class ConductorEntityMixin {

    @WrapOperation(method = "canReach", at = @At(value = "INVOKE", target = "Lcom/railwayteam/railways/content/conductor/ConductorEntity;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 sable$reachFromPlot(@Coerce final Entity conductor, final Operation<Vec3> original, @Local(argsOnly = true) final Vec3i pos) {
        final Vec3 position = original.call(conductor);
        final SubLevel subLevel = Sable.HELPER.getContaining(conductor.level(), new BlockPos(pos));

        if (subLevel == null || Sable.HELPER.getContaining(conductor.level(), position) == subLevel) {
            return position;
        }
        return subLevel.logicalPose().transformPositionInverse(position);
    }

    /**
     * The ray ends at the middle of the block and passes over a low one, such as a lever, without hitting anything. Its
     * end is then given in the world, where the conductor expects the position of the block.
     */
    @WrapOperation(method = "onSpyInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult sable$missInPlot(final Level level, final ClipContext context, final Operation<BlockHitResult> original, @Local(argsOnly = true) final BlockPos pos) {
        final BlockHitResult hit = original.call(level, context);

        if (hit.getType() != HitResult.Type.MISS || Sable.HELPER.getContaining(level, pos) == null) {
            return hit;
        }
        return BlockHitResult.miss(Vec3.atCenterOf(pos), hit.getDirection(), pos);
    }

}
