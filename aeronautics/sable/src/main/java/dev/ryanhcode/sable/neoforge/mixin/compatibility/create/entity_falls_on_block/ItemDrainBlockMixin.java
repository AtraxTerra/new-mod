package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.entity_falls_on_block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.content.fluids.drain.ItemDrainBlock;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Entities on a sub-level are outside of its plot, so the drain is looked for where they stand
 */
@Mixin(ItemDrainBlock.class)
public class ItemDrainBlockMixin {

    @WrapOperation(method = "onEntityMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"))
    private BlockPos sable$blockPosition(final Entity instance, final Operation<BlockPos> original) {
        final BlockPos onPos = instance.getOnPos();
        return Sable.HELPER.getContaining(instance.level(), onPos) != null ? onPos : original.call(instance);
    }
}
