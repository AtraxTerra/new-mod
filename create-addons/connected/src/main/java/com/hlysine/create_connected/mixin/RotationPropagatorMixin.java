package com.hlysine.create_connected.mixin;

import com.hlysine.create_connected.content.IConnectionForwardingBlock;
import com.hlysine.create_connected.content.ISplitShaftBlockEntity;
import com.zurrtum.create.content.kinetics.RotationPropagator;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(RotationPropagator.class)
public abstract class RotationPropagatorMixin {

    @Inject(
            method = "getAxisModifier",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void getSplitShaftModifier(KineticBlockEntity be, Direction direction, CallbackInfoReturnable<Float> cir) {
        if (!(be.hasSource() || be.isSource()))
            return;

        if (be instanceof ISplitShaftBlockEntity splitShaftBE) {
            cir.setReturnValue(splitShaftBE.getRotationSpeedModifier(direction));
        }
    }

    @Inject(
            method = "getPotentialNeighbourLocations",
            at = @At("RETURN")
    )
    private static void forwardConnection(KineticBlockEntity be, CallbackInfoReturnable<List<BlockPos>> cir) {
        cir.getReturnValue().replaceAll(pos -> create_connected$forward(be.getLevel(), be.getBlockPos(), pos));
    }

    @Unique
    private static BlockPos create_connected$forward(Level level, BlockPos source, BlockPos neighbour) {
        // some mods give positions of their own class, which mean more than a place
        if (neighbour.getClass() != BlockPos.class)
            return neighbour;
        while (!source.equals(neighbour) && level.getBlockState(neighbour).getBlock() instanceof IConnectionForwardingBlock forwardingBlock) {
            BlockPos next = forwardingBlock.forwardConnection(level, source, level.getBlockState(source), neighbour);
            if (!level.isLoaded(next))
                break;
            source = neighbour;
            neighbour = next;
        }
        return neighbour;
    }
}
