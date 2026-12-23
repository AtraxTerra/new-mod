package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.entity_falls_on_block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.logistics.chute.AbstractChuteBlock;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Entities on a sub-level are outside of its plot, so the chute is looked for at their position in the plot
 */
@Mixin(AbstractChuteBlock.class)
public class AbstractChuteBlockMixin {

    @WrapOperation(method = "onEntityMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;containing(Lnet/minecraft/core/Position;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos sable$containing(final Position position, final Operation<BlockPos> original, @Local(argsOnly = true) final Entity entity) {
        final SubLevel subLevel = Sable.HELPER.getContaining(entity.level(), entity.getOnPos());

        if (subLevel != null) {
            return original.call(subLevel.logicalPose().transformPositionInverse(entity.position()).add(0, 0.5, 0));
        }

        return original.call(position);
    }

    @WrapOperation(method = "onEntityMovement", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/logistics/box/PackageEntity;centerPackage(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)Z"))
    private boolean sable$centerPackage(final Entity entity, final Vec3 target, final Operation<Boolean> original) {
        return original.call(entity, Sable.HELPER.projectOutOfSubLevel(entity.level(), target));
    }
}
