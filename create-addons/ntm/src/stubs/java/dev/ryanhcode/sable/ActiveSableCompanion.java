package dev.ryanhcode.sable;

import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;

/** The signatures of Sable which this mod uses when Sable is there. Not in the jar. */
public class ActiveSableCompanion {
    public SubLevel getContaining(Level level, Position pos) {
        throw new AssertionError();
    }

    public Iterable<SubLevel> getAllIntersecting(Level level, BoundingBox3dc bounds) {
        throw new AssertionError();
    }
}
