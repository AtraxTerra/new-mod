package dev.ryanhcode.sable.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** The signatures of Sable which this mod uses when Sable is there. Not in the jar. */
public class SubLevelAssemblyHelper {
    public static void moveBlocks(ServerLevel level, AssemblyTransform transform, Iterable<BlockPos> blocks) {
        throw new AssertionError();
    }

    public static class AssemblyTransform {
        public BlockPos apply(BlockPos pos) {
            throw new AssertionError();
        }

        public ServerLevel getLevel() {
            throw new AssertionError();
        }
    }
}
