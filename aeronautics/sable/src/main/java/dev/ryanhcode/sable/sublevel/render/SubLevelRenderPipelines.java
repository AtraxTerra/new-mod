package dev.ryanhcode.sable.sublevel.render;

import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import dev.ryanhcode.sable.Sable;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/**
 * The terrain pipelines of sub-levels, one for each vanilla section layer.
 */
public final class SubLevelRenderPipelines {

    public static final String SUB_LEVEL_UNIFORM = "SubLevel";

    public static final RenderPipeline.Snippet TERRAIN_SNIPPET = RenderPipeline.builder(RenderPipelines.GENERIC_BLOCKS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.CHUNK_SECTION)
            .withBindGroupLayout(BindGroupLayout.builder().withUniform(SUB_LEVEL_UNIFORM, UniformType.UNIFORM_BUFFER).build())
            .withVertexShader(Sable.sablePath("core/sub_level_terrain"))
            .withFragmentShader("core/terrain")
            .buildSnippet();

    public static final RenderPipeline SOLID = RenderPipeline.builder(TERRAIN_SNIPPET)
            .withLocation(Sable.sablePath("pipeline/sub_level_solid"))
            .build();

    public static final RenderPipeline CUTOUT = RenderPipeline.builder(TERRAIN_SNIPPET)
            .withLocation(Sable.sablePath("pipeline/sub_level_cutout"))
            .withShaderDefine("ALPHA_CUTOUT", 0.5f)
            .build();

    public static final RenderPipeline TRANSLUCENT = RenderPipeline.builder(TERRAIN_SNIPPET)
            .withLocation(Sable.sablePath("pipeline/sub_level_translucent"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withShaderDefine("ALPHA_CUTOUT", 0.1f)
            .build();

    private SubLevelRenderPipelines() {
    }

    public static void register(final RegisterRenderPipelinesEvent event) {
        event.registerPipeline(SOLID);
        event.registerPipeline(CUTOUT);
        event.registerPipeline(TRANSLUCENT);
    }

    public static RenderPipeline get(final ChunkSectionLayer layer) {
        return switch (layer) {
            case SOLID -> SOLID;
            case CUTOUT -> CUTOUT;
            case TRANSLUCENT -> TRANSLUCENT;
        };
    }
}
