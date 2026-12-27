package dev.qwxon.tracks;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import dev.qwxon.tracks.client.TrackStrengthScrollBehaviour;
import dev.qwxon.tracks.index.TracksBlockEntityTypes;
import dev.qwxon.tracks.index.TracksPartialModels;
import dev.qwxon.tracks.index.TracksSpriteShifts;

public class TracksClient {

    public static void init() {
        TracksPartialModels.init();
        TracksSpriteShifts.init();
    }

    /**
     * What needs the registered objects
     */
    public static void setup() {
        BlockEntityBehaviour.addClient(TracksBlockEntityTypes.SABLE_TRACK.get(), TrackStrengthScrollBehaviour::new);
    }
}
