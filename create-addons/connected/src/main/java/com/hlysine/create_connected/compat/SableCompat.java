package com.hlysine.create_connected.compat;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.joml.Vector3d;

/**
 * Only loaded when Sable is there.
 */
public class SableCompat {

    /**
     * The distance between two blocks, where the ships they may belong to are now.
     */
    public static double distanceSquared(Level level, BlockPos from, BlockPos to) {
        return actualPosition(level, from).distanceSquared(actualPosition(level, to));
    }

    private static Vector3d actualPosition(Level level, BlockPos pos) {
        Vector3d position = new Vector3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, position);
        if (subLevel != null)
            subLevel.logicalPose().transformPosition(position);
        return position;
    }
}
