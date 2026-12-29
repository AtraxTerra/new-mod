package dev.ryanhcode.sable.companion.math;

import net.minecraft.world.phys.Vec3;

/** The signatures of Sable which this mod uses when Sable is there. Not in the jar. */
public interface Pose3dc {
    default Vec3 transformPosition(Vec3 position) {
        throw new AssertionError();
    }

    default Vec3 transformPositionInverse(Vec3 position) {
        throw new AssertionError();
    }
}
