package dev.ryanhcode.sable.api.block;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What this mod uses of Sable, only to compile against it: this is not in the jar, the class of Sable is used in the game
 */
public interface BlockSubLevelAssemblyListener {
    void afterMove(ServerLevel originLevel, ServerLevel resultingLevel, BlockState newState, BlockPos oldPos, BlockPos newPos);

    default void afterAllMoved(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos, final SubLevelAssemblyHelper.AssemblyTransform transform) {
    }
}
