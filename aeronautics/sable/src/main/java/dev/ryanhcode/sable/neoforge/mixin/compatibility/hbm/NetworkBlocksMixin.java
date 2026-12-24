package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * These join their network when they are placed, which moving them to a sub-level skips.
 */
@Pseudo
@Mixin(targets = {
        // HBM 1.0.5
        "com.hbm.blocks.generic.RebarBlock",
        "com.hbm.blocks.machine.FoundryChannelBlock",
        "com.hbm.blocks.network.CableConductorBlock",
        "com.hbm.blocks.network.pneumatic.PneumaticStorageBlock",
        // HBM 1.0.3
        "com.hbm.blocks.machine.FoundryChannel",
        "com.hbm.blocks.generic.BlockRebar",
        // Both
        "com.hbm.blocks.network.CableBlock",
        "com.hbm.blocks.network.CableConductorBlockBase",
        "com.hbm.blocks.network.PylonBlock",
        "com.hbm.blocks.network.PylonLargeBlock",
        "com.hbm.blocks.network.PylonMediumBlock",
        "com.hbm.blocks.network.SubstationBlock",
        "com.hbm.blocks.network.pneumatic.PneumaticStorageBlockBase",
        "com.hbm.blocks.network.pneumatic.PneumoTubeBlock",
        "com.hbm.blocks.network.pneumatic.PneumoTubePaintableBlock"
}, remap = false)
public class NetworkBlocksMixin implements BlockSubLevelAssemblyListener {

    @Override
    public void afterMove(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos) {
    }

    @Override
    public void afterAllMoved(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos, final SubLevelAssemblyHelper.AssemblyTransform transform) {
        newState.onPlace(resultingLevel, newPos, Blocks.AIR.defaultBlockState(), true);
    }
}
