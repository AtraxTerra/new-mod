package dev.qwxon.tracks.index;

import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import dev.qwxon.tracks.Tracks;

public class TracksPartialModels {
    public static final PartialModel WHEELS = block("wheels");
    public static final PartialModel COGS = block("cogs");

    private static PartialModel block(final String path) {
        return PartialModel.of(Tracks.path("block/" + path));
    }

    public static void init() {
    }
}
