package dev.eriksonn.aeronautics.client.render;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.eriksonn.aeronautics.Aeronautics;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.Optional;

public final class AeroRenderPipelines {

    /**
     * What the effects write for a vertex. The one of the blocks in another order: with a shader pack, Iris replaces that one
     * by its own, which has more to fill and does not fit the shaders of this mod
     */
    static final VertexFormat EFFECT_FORMAT = VertexFormat.builder(0)
            .addAttribute(DefaultVertexFormat.POSITION_SEMANTIC_NAME, GpuFormat.RGB32_FLOAT)
            .addAttribute(DefaultVertexFormat.UV0_SEMANTIC_NAME, GpuFormat.RG32_FLOAT)
            .addAttribute(DefaultVertexFormat.COLOR_SEMANTIC_NAME, GpuFormat.RGBA8_UNORM)
            .addAttribute(DefaultVertexFormat.UV2_SEMANTIC_NAME, GpuFormat.RG16_SINT)
            .build();

    private static final RenderPipeline.Snippet LEVITITE_SNIPPET = RenderPipeline.builder(RenderPipelines.GENERIC_BLOCKS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayout.builder().withSampler("NoiseSampler").withUniform("Levitite", UniformType.UNIFORM_BUFFER).build())
            .withVertexShader(Aeronautics.path("core/levitite"))
            .withFragmentShader(Aeronautics.path("core/levitite"))
            .withVertexBinding(0, EFFECT_FORMAT)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .buildSnippet();

    /**
     * On top of the same faces of the terrain
     */
    static final RenderPipeline LEVITITE = RenderPipeline.builder(LEVITITE_SNIPPET)
            .withLocation(Aeronautics.path("pipeline/levitite"))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1.0f, 10.0f))
            .build();

    static final RenderPipeline LEVITITE_GHOST = RenderPipeline.builder(LEVITITE_SNIPPET)
            .withLocation(Aeronautics.path("pipeline/levitite_ghost"))
            .withBindGroupLayout(BindGroupLayout.builder().withSampler("SceneDepthSampler").build())
            .withShaderDefine("GHOST")
            .withDepthStencilState(Optional.empty())
            .withCull(false)
            .build();

    public static final RenderPipeline HOT_AIR = RenderPipeline.builder()
            .withLocation(Aeronautics.path("pipeline/hot_air"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayout.builder().withSampler("SideSampler").withSampler("TopSampler").withUniform("HotAir", UniformType.UNIFORM_BUFFER).build())
            .withVertexShader(Aeronautics.path("core/hot_air"))
            .withFragmentShader(Aeronautics.path("core/hot_air"))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            // In front of the blocks around it
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 0.5f, 30.0f))
            .build();

    public static final RenderPipeline HOT_AIR_BLEND = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
            .withLocation(Aeronautics.path("pipeline/hot_air_blend"))
            .withVertexShader("core/screenquad")
            .withFragmentShader(Aeronautics.path("core/hot_air_blend"))
            .withBindGroupLayout(BindGroupLayout.builder()
                    .withSampler("SceneSampler").withSampler("SceneDepthSampler").withSampler("HotAirSampler").withSampler("HotAirDepthSampler")
                    .build())
            .build();

    private static final RenderPipeline BURNER_FLAME_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Aeronautics.path("pipeline/burner_flame"))
            .withVertexShader(Aeronautics.path("core/burner_flame"))
            .withFragmentShader(Aeronautics.path("core/burner_flame"))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, EFFECT_FORMAT)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withCull(false)
            .build();

    /**
     * The light coordinates of the vertices are the progress of the animation, the color has its style:
     * see {@code core/burner_flame.vsh}
     */
    private static final RenderType BURNER_FLAME = RenderType.create(Aeronautics.MOD_ID + ":burner_flame",
            RenderSetup.builder(BURNER_FLAME_PIPELINE).withTexture("Sampler0", Aeronautics.path("textures/effects/fire_palette.png")).createRenderSetup());

    private AeroRenderPipelines() {
    }

    public static RenderType burnerFlame() {
        return BURNER_FLAME;
    }

    public static void register(final RegisterRenderPipelinesEvent event) {
        event.registerPipeline(LEVITITE);
        event.registerPipeline(LEVITITE_GHOST);
        event.registerPipeline(HOT_AIR);
        event.registerPipeline(HOT_AIR_BLEND);
        event.registerPipeline(BURNER_FLAME_PIPELINE);
    }
}
