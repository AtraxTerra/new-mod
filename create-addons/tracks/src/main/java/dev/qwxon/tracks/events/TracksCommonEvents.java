package dev.qwxon.tracks.events;

import dev.qwxon.tracks.content.blocks.sable_track.SableTrackBlockEntity;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;

public class TracksCommonEvents {

    public static void physicsTick(final SubLevelPhysicsSystem physicsSystem, final double timeStep) {
        SableTrackBlockEntity.applyAllBatchedForces();
    }
}
