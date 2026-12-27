package dev.qwxon.tracks.index;

import dev.qwxon.tracks.Tracks;
import dev.qwxon.tracks.content.blocks.sable_track.SableTrackBlock;
import dev.qwxon.tracks.content.items.TrackMountBlockItem;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.core.BlockEntry;
import dev.simulated_team.simulated.registrate.core.SharedProperties;
import net.minecraft.world.level.material.MapColor;

public class TracksBlocks {
    private static final SimulatedRegistrate REGISTRATE = Tracks.getRegistrate();

    public static final BlockEntry<SableTrackBlock> TRACK_MOUNT = REGISTRATE.block("track_mount", SableTrackBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false))
            .item(TrackMountBlockItem::new)
            .build()
            .register();

    public static void init() {
    }
}
