package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.VertexFormat;
import fr.atraxterra.ondedechoc.OndeDeChoc;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.List;
import java.util.Optional;

/** Les passes de dessin de l'addon. */
public final class Pipelines {

    /** Une bouffee par instance : 48 octets, dans l'ordre de Puffs. */
    static final VertexFormat PUFF = VertexFormat.builder(1)
            .addAttribute("Place", GpuFormat.RGBA32_FLOAT)
            .addAttribute("Shape", GpuFormat.RGBA32_FLOAT)
            .addAttribute("Tint", GpuFormat.RGBA8_UNORM)
            .addAttribute("Macro", GpuFormat.RGBA8_SNORM)
            .addAttribute("Glow", GpuFormat.RGBA8_UNORM)
            .addAttribute("Misc", GpuFormat.RGBA8_UNORM)
            .build();

    /** La fumee est calculee a part, avec plus de lumiere que l'ecran n'en montre. */
    static final GpuFormat HDR = GpuFormat.RGBA16_FLOAT;

    private static final BlendFunction ADD = new BlendFunction(BlendFactor.ONE, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE);

    /** Mesure le decor, avant que la fumee ne passe devant. */
    static final RenderPipeline DECOR = base("decor", "full", "decor",
            BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER)
                    .withSampler("SceneDepth").withSampler("FarDepth").withSampler("FarColor").build())
            .withColorTargetState(new ColorTargetState(Optional.empty(), HDR, ColorTargetState.WRITE_ALL))
            .build();

    static final RenderPipeline PUFFS = base("puffs", "puff", "puff",
            BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER)
                    .withSampler("Noise").withSampler("Palette").withSampler("Decor").withSampler("Lightmap").build())
            .withVertexBinding(0, PUFF)
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA), HDR, ColorTargetState.WRITE_ALL))
            .build();

    /** Les etincelles et les cendres, trop fines pour la fumee calculee a part : a meme l'ecran. */
    static final RenderPipeline SPARKS = base("sparks", "puff", "puff",
            BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER)
                    .withSampler("Noise").withSampler("Palette").withSampler("Decor").withSampler("Lightmap").build())
            .withShaderDefine("SHARP")
            .withVertexBinding(0, PUFF)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
            .build();

    static final RenderPipeline MERGE = base("merge", "full", "merge",
            BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER).withSampler("Smoke").build())
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
            .build();

    static final RenderPipeline LIGHT = base("light", "full", "light", scene())
            .withColorTargetState(new ColorTargetState(ADD))
            .build();

    static final RenderPipeline SHOCK = base("shock", "full", "shock", scene())
            .withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, ColorTargetState.WRITE_COLOR))
            .build();

    static final List<RenderPipeline> ALL = List.of(DECOR, PUFFS, SPARKS, MERGE, LIGHT, SHOCK);

    private Pipelines() {
    }

    private static BindGroupLayout scene() {
        return BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER)
                .withSampler("SceneColor").withSampler("SceneDepth").withSampler("FarDepth").withSampler("FarColor").build();
    }

    private static RenderPipeline.Builder base(String name, String vertex, String fragment, BindGroupLayout own) {
        return RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
                .withBindGroupLayout(own)
                .withLocation(OndeDeChoc.id("pipeline/" + name))
                .withVertexShader(OndeDeChoc.id("core/" + vertex))
                .withFragmentShader(OndeDeChoc.id("core/" + fragment))
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                .withCull(false);
    }

    public static void register(RegisterRenderPipelinesEvent event) {
        ALL.forEach(event::registerPipeline);
    }
}
