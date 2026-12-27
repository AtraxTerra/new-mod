package dev.qwxon.tracks.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class TracksServerConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLE_TERRAIN_DEBUG_VISUALIZATION;

    static {
        final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("server");
        ENABLE_TERRAIN_DEBUG_VISUALIZATION = builder
                .comment("Shows debug particles for drive wheel centers, terrain raycasts and terrain hit results. Disabled by default.")
                .define("enableTerrainDebugVisualization", false);
        builder.pop();
        SPEC = builder.build();
    }

    public static boolean terrainDebugVisualizationEnabled() {
        return ENABLE_TERRAIN_DEBUG_VISUALIZATION.get();
    }
}
