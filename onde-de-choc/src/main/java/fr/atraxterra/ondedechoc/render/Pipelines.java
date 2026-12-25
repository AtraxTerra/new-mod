package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.VertexFormat;
import fr.atraxterra.ondedechoc.OndeDeChoc;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.List;
import java.util.Optional;

/** Les trois passes de dessin de l'addon. */
public final class Pipelines {

    /** Un sprite par instance : 48 octets, dans l'ordre de Sprites. */
    static final VertexFormat SPRITE = VertexFormat.builder(1)
            .addAttribute("Place", GpuFormat.RGBA32_FLOAT)
            .addAttribute("Shape", GpuFormat.RGBA32_FLOAT)
            .addAttribute("Tint", GpuFormat.RGBA8_UNORM)
            .addAttribute("Macro", GpuFormat.RGBA8_SNORM)
            .addAttribute("Look", GpuFormat.RGBA8_UNORM)
            .addAttribute("Misc", GpuFormat.RGBA8_UNORM)
            .build();

    private static final BlendFunction ADD = new BlendFunction(BlendFactor.ONE, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE);

    /** Range dans une profondeur a part le decor tel qu'on le voit, pour que les sprites passent derriere. */
    static final RenderPipeline DECOR = base("decor", "full", "decor",
            BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER)
                    .withSampler("SceneDepth").withSampler("FarDepth").withSampler("FarColor").build())
            .withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, ColorTargetState.WRITE_NONE))
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
            .build();

    /** La lueur du feu sur le terrain. */
    static final RenderPipeline LIGHT = base("light", "full", "light",
            BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER)
                    .withSampler("SceneColor").withSampler("SceneDepth").withSampler("FarDepth").withSampler("FarColor").build())
            .withColorTargetState(new ColorTargetState(ADD))
            .build();

    static final RenderPipeline SPRITES = base("sprites", "sprite", "sprite",
            BindGroupLayout.builder().withUniform("OndeFrame", UniformType.UNIFORM_BUFFER)
                    .withSampler("Shapes").withSampler("Palette").withSampler("Lightmap").build())
            .withVertexBinding(0, SPRITE)
            .withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, ColorTargetState.WRITE_COLOR))
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();

    static final List<RenderPipeline> ALL = List.of(DECOR, LIGHT, SPRITES);

    private Pipelines() {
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
