package dev.ryanhcode.sable;

import net.neoforged.fml.loading.FMLEnvironment;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderDispatcher;
import dev.ryanhcode.sable.render.dynamic_shade.SableDynamicDirectionalShading;
import dev.ryanhcode.sable.render.water_occlusion.WaterOcclusionRenderer;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.ApiStatus;


public final class SableClientConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ATTEMPT_UDP_NETWORKING;
    public static final ModConfigSpec.BooleanValue SUB_LEVEL_DYNAMIC_SHADING;
    public static final ModConfigSpec.BooleanValue SUB_LEVEL_WATER_OCCLUSION;
    public static final ModConfigSpec.BooleanValue DEBUG_DRAW_LOADED_CHUNKS;
    public static final ModConfigSpec.DoubleValue INTERPOLATION_DELAY;
    public static final ModConfigSpec.DoubleValue ZOOM_SENSITIVITY;

    static {
        final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();


        SUB_LEVEL_DYNAMIC_SHADING = builder
                .comment("Whether sub-levels should apply block shading dynamically")
                .define("sub_level_dynamic_shading", true);
        SUB_LEVEL_WATER_OCCLUSION = builder
                .comment("Whether sub-levels can occlude the water surface")
                .define("sub_level_water_occlusion", true);
        DEBUG_DRAW_LOADED_CHUNKS = builder
                .comment("Whether to draw loaded chunks on the client in the chunk debug renderer")
                .define("debug_draw_loaded_chunks", !FMLEnvironment.isProduction());
        INTERPOLATION_DELAY = builder
                .comment("The distance back in game-ticks that the snapshot interpolation should operate")
                .defineInRange("sub_level_snapshot_interpolation_delay_ticks", 1.5, 0.0, 100.0);
        ZOOM_SENSITIVITY = builder
                .comment("The zoom sensitivity for sub-level camera types")
                .defineInRange("sub_level_zoom_sensitivity", 0.2, 0.0, 100.0);
        ATTEMPT_UDP_NETWORKING = builder
                .comment("If Sable should attempt to establish a UDP connection with the server, to receive sub-level movement data over a UDP channel")
                .define("attempt_udp_networking", true);

        SPEC = builder.build();
    }

    @ApiStatus.Internal
    public static void onUpdate(final boolean notify) {
        final boolean shadingChanged = SableDynamicDirectionalShading.isEnabled() != SUB_LEVEL_DYNAMIC_SHADING.getAsBoolean();

        SableDynamicDirectionalShading.setIsEnabled(SUB_LEVEL_DYNAMIC_SHADING.getAsBoolean());
        WaterOcclusionRenderer.setIsEnabled(SUB_LEVEL_WATER_OCCLUSION.getAsBoolean());

        if (notify && shadingChanged) {
            final Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> SubLevelRenderDispatcher.get().rebuild(minecraft.level));
        }
    }
}
