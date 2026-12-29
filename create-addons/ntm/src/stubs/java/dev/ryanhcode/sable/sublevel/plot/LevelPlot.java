package dev.ryanhcode.sable.sublevel.plot;

import dev.ryanhcode.sable.companion.math.BoundingBox3ic;

/** The signatures of Sable which this mod uses when Sable is there. Not in the jar. */
public abstract class LevelPlot {
    public BoundingBox3ic getBoundingBox() {
        throw new AssertionError();
    }
}
