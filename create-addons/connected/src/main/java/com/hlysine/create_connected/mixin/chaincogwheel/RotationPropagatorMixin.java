package com.hlysine.create_connected.mixin.chaincogwheel;

import com.hlysine.create_connected.content.KineticHelper;
import com.hlysine.create_connected.registries.CCBlocks;
import com.zurrtum.create.content.kinetics.RotationPropagator;
import com.zurrtum.create.content.kinetics.base.IRotate;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.chainDrive.ChainDriveBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An encased chain cogwheel is a chain drive for Create: two of them which the chain doesn't join turn each other as
 * cogwheels, and unlike chain drives, cogwheels also look for others which are not next to them.
 */
@Mixin(value = RotationPropagator.class, remap = false)
public class RotationPropagatorMixin {
    @Inject(
            method = "getRotationSpeedModifier",
            at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/kinetics/chainDrive/ChainDriveBlock;areBlocksConnected(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"),
            cancellable = true
    )
    private static void handleChainCogwheels(KineticBlockEntity from, KineticBlockEntity to, CallbackInfoReturnable<Float> cir) {
        Direction direction = KineticHelper.directionOf(to.getBlockPos().subtract(from.getBlockPos()));
        if (direction == null) {
            cir.setReturnValue(0f);
            return;
        }

        BlockState stateFrom = from.getBlockState();
        BlockState stateTo = to.getBlockState();
        if (!CCBlocks.ENCASED_CHAIN_COGWHEEL.has(stateFrom) || !CCBlocks.ENCASED_CHAIN_COGWHEEL.has(stateTo))
            return;
        if (ChainDriveBlock.areBlocksConnected(stateFrom, stateTo, direction))
            return;
        Axis axis = ((IRotate) stateFrom.getBlock()).getRotationAxis(stateFrom);
        boolean meshing = direction.getAxis() != axis && axis == ((IRotate) stateTo.getBlock()).getRotationAxis(stateTo);
        cir.setReturnValue(meshing ? -1f : 0f);
    }
}
