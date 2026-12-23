package dev.ryanhcode.sable.neoforge.mixin.compatibility.entityculling;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * EntityCulling tests block entities against the frustum by itself, before the dispatcher does. Give it the bounds
 * the block entities of sub-levels are drawn at instead of those in the plot, which are never in view.
 */
@Pseudo
@Mixin(targets = "dev.tr7zw.entityculling.EntityCullingMod")
public class EntityCullingModMixin {

    @ModifyReturnValue(method = "setupAABB(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;", at = @At("RETURN"))
    private AABB sable$drawnBounds(final AABB original, @Local(argsOnly = true) final BlockEntity blockEntity) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity);

        if (subLevel == null || original.isInfinite()) {
            return original;
        }

        final BoundingBox3d box = new BoundingBox3d(original);
        return box.transform(subLevel.renderPose(), box).toMojang();
    }
}
