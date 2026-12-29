package dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.hbm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** The signatures of Sable which this mod uses when Sable is there. Not in the jar. */
public final class PlotView {
    public static void run(Level level, BlockPos pos, Runnable action) {
        throw new AssertionError();
    }
}
