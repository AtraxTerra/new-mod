package dev.simulated_team.simulated.index;

import dev.simulated_team.simulated.content.end_sea.EndSeaShadowRenderer;
import dev.simulated_team.simulated.content.end_sea.EndSeaRenderer;
import dev.simulated_team.simulated.content.entities.diagram.screen.DiagramPicture;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.zurrtum.create.client.foundation.render.CreateRenderTypes;
import dev.simulated_team.simulated.Simulated;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import com.mojang.blaze3d.pipeline.DepthStencilState;
import java.util.function.Function;

public final class SimRenderTypes {

    private static final RenderPipeline LASER_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Simulated.path("pipeline/laser"))
            .withVertexShader(Simulated.path("core/laser"))
            .withFragmentShader(Simulated.path("core/laser"))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withCull(false)
            .build();

    private static final RenderPipeline LENS_PIPELINE = RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
            .withLocation(Simulated.path("pipeline/laser_pointer_lens"))
            .withFragmentShader(Simulated.path("core/lens"))
            .build();

    private static final RenderPipeline DIODE_PIPELINE = RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
            .withLocation(Simulated.path("pipeline/redstone_accumulator_diode"))
            .withVertexShader(Simulated.path("core/diode"))
            .withFragmentShader(Simulated.path("core/diode"))
            .build();

    private static final RenderPipeline SPRING_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withLocation(Simulated.path("pipeline/spring"))
            .withVertexShader(Simulated.path("core/spring"))
            .withFragmentShader(Simulated.path("core/spring"))
            .build();

    private static final RenderType LASER = RenderType.create(Simulated.MOD_ID + ":laser",
            RenderSetup.builder(LASER_PIPELINE).sortOnUpload().createRenderSetup());

    private static final RenderType LENS = RenderType.create(Simulated.MOD_ID + ":laser_pointer_lens",
            RenderSetup.builder(LENS_PIPELINE).withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS).useLightmap().affectsCrumbling().createRenderSetup());

    private static final RenderType DIODE = RenderType.create(Simulated.MOD_ID + ":redstone_accumulator_diode",
            RenderSetup.builder(DIODE_PIPELINE).withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS).useLightmap().affectsCrumbling().createRenderSetup());

    private static final Function<Identifier, RenderType> SPRING = Util.memoize((Identifier texture) -> RenderType.create(Simulated.MOD_ID + ":spring",
            RenderSetup.builder(SPRING_PIPELINE).withTexture("Sampler0", texture).useLightmap().affectsCrumbling().createRenderSetup()));

    private static final Identifier LOCK_TEXTURE = Simulated.path("textures/gui/lock.png");
    private static final Identifier ROPE_TEXTURE = Simulated.path("textures/block/rope_particle.png");

    private SimRenderTypes() {
    }

    public static void registerPipelines(final RegisterRenderPipelinesEvent event) {
        event.registerPipeline(LASER_PIPELINE);
        event.registerPipeline(LENS_PIPELINE);
        event.registerPipeline(DIODE_PIPELINE);
        event.registerPipeline(SPRING_PIPELINE);
        event.registerPipeline(DiagramPicture.PIPELINE);
        event.registerPipeline(EndSeaRenderer.PIPELINE);
        event.registerPipeline(EndSeaShadowRenderer.SPREAD_PIPELINE);
    }

    public static RenderType laser() {
        return LASER;
    }

    public static RenderType lens() {
        return LENS;
    }

    /**
     * The alpha of the vertices goes from the lit half of the texture (0) to the unlit one (1)
     */
    public static RenderType diode() {
        return DIODE;
    }

    public static RenderType lock() {
        return RenderTypes.textSeeThrough(LOCK_TEXTURE);
    }

    public static RenderType rope() {
        return RenderTypes.entityCutoutCull(ROPE_TEXTURE);
    }

    public static RenderType itemGlowingSolid() {
        return CreateRenderTypes.itemGlowingSolid();
    }

    public static RenderType itemGlowingTranslucent() {
        return CreateRenderTypes.itemGlowingTranslucent();
    }

    /**
     * The color of the vertices is laid over the texture according to its alpha
     */
    public static RenderType spring(final Identifier texture) {
        return SPRING.apply(texture);
    }
}
