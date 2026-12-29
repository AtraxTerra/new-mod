package dev.ryanhcode.sable.sublevel;

import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;

/** The signatures of Sable which this mod uses when Sable is there. Not in the jar. */
public abstract class SubLevel {
    public Pose3d logicalPose() {
        throw new AssertionError();
    }

    public LevelPlot getPlot() {
        throw new AssertionError();
    }

    public boolean isRemoved() {
        throw new AssertionError();
    }
}
