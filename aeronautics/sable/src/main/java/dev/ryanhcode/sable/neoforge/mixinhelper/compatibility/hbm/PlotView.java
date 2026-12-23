package dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.hbm;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

/**
 * Searching for entities from a sub-level finds those around it in the level. Machines then subtract their own position,
 * which is in the plot, from the one of the entity: they push it the wrong way, or follow a line of millions of blocks to
 * it, loading every chunk on the way. While a block of a sub-level is at work, entities of the level are therefore shown
 * where they would be in its plot.
 */
public final class PlotView {
    private static final ThreadLocal<SubLevel> CURRENT = new ThreadLocal<>();

    private PlotView() {
    }

    public static void run(final Level level, final BlockPos pos, final Runnable action) {
        final SubLevel previous = CURRENT.get();
        final SubLevel subLevel = level == null ? null : Sable.HELPER.getContaining(level, pos);

        if (previous == subLevel) {
            action.run();
            return;
        }

        CURRENT.set(subLevel);
        try {
            action.run();
        } finally {
            CURRENT.set(previous);
        }
    }

    /**
     * @return the sub-level to show the entity in, null if its coordinates are fine as they are
     */
    private static @Nullable SubLevel viewer(final Entity entity) {
        final SubLevel subLevel = CURRENT.get();

        if (subLevel == null || entity.level() != subLevel.getLevel() || Sable.HELPER.getContaining(entity.level(), entity.blockPosition()) != null) {
            return null;
        }

        return subLevel;
    }

    public static Vec3 position(final Entity entity, final Vec3 position) {
        final SubLevel subLevel = viewer(entity);
        return subLevel == null ? position : subLevel.logicalPose().transformPositionInverse(position);
    }

    /**
     * @return how far the entity is moved to show it in the plot
     */
    public static Vec3 offset(final Entity entity) {
        final SubLevel subLevel = viewer(entity);
        final Vec3 position = new Vec3(entity.getX(), entity.getY(), entity.getZ());
        return subLevel == null ? Vec3.ZERO : subLevel.logicalPose().transformPositionInverse(position).subtract(position);
    }

    public static Vec3 toPlot(final Entity entity, final Vec3 direction) {
        final SubLevel subLevel = viewer(entity);
        if (subLevel == null) {
            return direction;
        }
        final Vector3d result = subLevel.logicalPose().orientation().transformInverse(new Vector3d(direction.x, direction.y, direction.z));
        return new Vec3(result.x, result.y, result.z);
    }

    public static Vec3 toLevel(final Entity entity, final Vec3 direction) {
        final SubLevel subLevel = viewer(entity);
        if (subLevel == null) {
            return direction;
        }
        final Vector3d result = subLevel.logicalPose().orientation().transform(new Vector3d(direction.x, direction.y, direction.z));
        return new Vec3(result.x, result.y, result.z);
    }
}
