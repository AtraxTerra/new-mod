package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Ducts join their network when they are placed, which moving them to a sub-level skips. The network also holds the fluid
 * they are set to.
 */
@Pseudo
@Mixin(targets = {
        "com.hbm.blocks.network.FluidDuctBlock",
        "com.hbm.blocks.network.FluidDuctBlockBase"
}, remap = false)
public class FluidDuctBlockBaseMixin implements BlockSubLevelAssemblyListener {

    @Override
    public void afterMove(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos) {
    }

    @Override
    public void afterAllMoved(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos, final SubLevelAssemblyHelper.AssemblyTransform transform) {
        newState.onPlace(resultingLevel, newPos, Blocks.AIR.defaultBlockState(), true);

        final Fluid fluid = FluidPipeBlockInvoker.sable$pipeFluidAt(originLevel, oldPos);
        if (fluid != null) {
            FluidPipeBlockInvoker.sable$retypeNode(resultingLevel, newPos.asLong(), fluid);
        }
    }
}
