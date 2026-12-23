package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.inventory_manipulation;

import net.minecraft.world.phys.Vec3;
import com.google.common.base.Predicate;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.zurrtum.create.foundation.blockEntity.behaviour.inventory.CapManipulationBehaviourBase;
import dev.ryanhcode.sable.ActiveSableCompanion;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CapManipulationBehaviourBase.class)
public class CapManipulationBehaviourBaseMixin {

    @Shadow
    protected Predicate<BlockEntity> filter;

    @WrapOperation(method = "findNewCapability", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity sable$findNewCapOnSubLevel(final Level level, final BlockPos blockPos, final Operation<BlockEntity> original, @Share("caughtPos") final LocalRef<BlockPos> caughtPos) {
        final ActiveSableCompanion helper = Sable.HELPER;
        return helper.runIncludingSubLevels(level, Vec3.atCenterOf(blockPos), true, helper.getContaining(level, blockPos), (subLevel, internalPos) -> {
            final BlockEntity caughtBE = original.call(level, internalPos);

            if (caughtBE != null && this.filter.test(caughtBE)) {
                caughtPos.set(internalPos.immutable());
                return caughtBE;
            }

            return null;
        });
    }

    @WrapOperation(method = "findNewCapability", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/foundation/blockEntity/behaviour/inventory/CapManipulationBehaviourBase;getCapability(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/core/Direction;)Ljava/lang/Object;"))
    private Object sable$redirectPos(final CapManipulationBehaviourBase<?, ?> instance, final Level level, final BlockPos pos, final BlockEntity blockEntity, final Direction side, final Operation<Object> original, @Share("caughtPos") final LocalRef<BlockPos> caughtPos) {
        return original.call(instance, level, caughtPos.get() != null ? caughtPos.get() : pos, blockEntity, side);
    }
}
