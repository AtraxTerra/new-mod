package dev.qwxon.tracks.index;

import dev.qwxon.tracks.Tracks;
import dev.qwxon.tracks.content.blocks.sable_track.SableTrackBlockEntity;
import dev.qwxon.tracks.content.blocks.sable_track.SableTrackRenderer;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.core.BlockEntityEntry;

public class TracksBlockEntityTypes {
    private static final SimulatedRegistrate REGISTRATE = Tracks.getRegistrate();

    public static final BlockEntityEntry<SableTrackBlockEntity> SABLE_TRACK = REGISTRATE
            .blockEntity("sable_track", SableTrackBlockEntity::new)
            .validBlocks(TracksBlocks.TRACK_MOUNT)
            .renderer(() -> SableTrackRenderer::new)
            .register();

    public static void init() {
    }
}
