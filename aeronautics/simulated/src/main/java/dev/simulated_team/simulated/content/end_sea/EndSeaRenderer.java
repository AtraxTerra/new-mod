package dev.simulated_team.simulated.content.end_sea;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import dev.simulated_team.simulated.Simulated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Renders the end-sea effect: layers of stars, which only appear close to what is in the sea
 */
public class EndSeaRenderer {

    private static final Identifier SKY = Identifier.withDefaultNamespace("textures/entity/end_portal.png");
    private static final int LAYER_COUNT = 48;

    /**
     * The overlay coordinates are those of the shadow map, the first light coordinate is the index of the layer
     */
    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Simulated.path("pipeline/end_sea"))
            .withVertexShader(Simulated.path("core/end_sea"))
            .withFragmentShader(Simulated.path("core/end_sea"))
            .withBindGroupLayout(BindGroupLayout.builder().withSampler("SkySampler").withSampler("ShadowDepthSampler").withSampler("ShadowStrengthSampler").build())
            .withShaderDefine("SHADOW_VOLUME_SIZE", EndSeaShadowRenderer.SHADOW_VOLUME_RADIUS)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ONE, BlendFactor.ONE)))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .withCull(false)
            .build();

    private static final Vec3[] LAYER_COLORS = new Vec3[]{
            new Vec3(0.022087, 0.098399, 0.110818),
            new Vec3(0.011892, 0.095924, 0.089485),
            new Vec3(0.027636, 0.101689, 0.100326),
            new Vec3(0.046564, 0.109883, 0.114838),
            new Vec3(0.064901, 0.117696, 0.097189),
            new Vec3(0.063761, 0.086895, 0.123646),
            new Vec3(0.084817, 0.111994, 0.166380),
            new Vec3(0.097489, 0.154120, 0.091064),
            new Vec3(0.106152, 0.131144, 0.195191),
            new Vec3(0.097721, 0.110188, 0.187229),
            new Vec3(0.133516, 0.138278, 0.148582),
            new Vec3(0.070006, 0.243332, 0.235792),
            new Vec3(0.196766, 0.142899, 0.214696),
            new Vec3(0.047281, 0.315338, 0.321970),
            new Vec3(0.204675, 0.390010, 0.302066),
            new Vec3(0.080955, 0.314821, 0.661491)
    };

    static {
        for (int i = 0; i < LAYER_COLORS.length; i++) {
            LAYER_COLORS[i] = LAYER_COLORS[i].normalize();
        }
    }

    /**
     * Draws the sea over the level, with the shadows of the last frame
     */
    public static void render(final Vec3 camera, final Matrix4f view) {
        final Minecraft minecraft = Minecraft.getInstance();
        final EndSeaPhysics physics = EndSeaPhysicsData.of(minecraft.level);
        final RenderTarget shadows = EndSeaShadowRenderer.getShadows();

        if (physics == null || shadows == null || minecraft.player == null) {
            return;
        }

        try (final ByteBufferBuilder memory = ByteBufferBuilder.exactlySized(LAYER_COUNT * 4 * DefaultVertexFormat.ENTITY.getVertexSize());
             final MeshData mesh = buildLayers(memory, physics, camera, minecraft.player.tickCount + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
             final GpuBuffer vertices = RenderSystem.getDevice().createBuffer(() -> "End sea vertices", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer())) {
            final int indexCount = mesh.drawState().indexCount();
            final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            final GpuBuffer indexBuffer = indices.getBuffer(indexCount);
            final var transforms = RenderSystem.getDynamicUniforms().writeTransform(view, new Vector4f(1.0f), new Vector3f(), new Matrix4f());
            final AbstractTexture sky = minecraft.getTextureManager().getTexture(SKY);
            final GpuSampler nearest = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            final RenderTarget target = minecraft.gameRenderer.mainRenderTarget();

            try (final RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                    .createRenderPass(() -> "End sea", target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
                pass.setPipeline(PIPELINE);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                pass.bindTexture("SkySampler", sky.getTextureView(), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
                pass.bindTexture("ShadowDepthSampler", shadows.getDepthTextureView(), nearest);
                pass.bindTexture("ShadowStrengthSampler", shadows.getColorTextureView(), nearest);
                pass.setVertexBuffer(0, vertices.slice());
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(indexCount, 1, 0, 0, 0);
            }
        }
    }

    private static MeshData buildLayers(final ByteBufferBuilder memory, final EndSeaPhysics physics, final Vec3 camera, final float renderTime) {
        final BufferBuilder builder = new BufferBuilder(memory, PrimitiveTopology.QUADS, DefaultVertexFormat.ENTITY);
        final Vector3dc origin = EndSeaShadowRenderer.getLastRenderOrigin();
        final float radius = EndSeaShadowRenderer.SHADOW_VOLUME_RADIUS;
        final float uvScale = radius * 2.0f / 25.0f;

        for (int i = 0; i < LAYER_COUNT; i++) {
            final Vec3 color = LAYER_COLORS[i % LAYER_COLORS.length];
            final float y = (float) (physics.startY() - camera.y) - i / 2.0f;
            final float u = (float) (color.x + color.y + origin.x() / radius * uvScale / 2.0f);
            final float v = (float) (Mth.frac(renderTime / 2000.0) + origin.z() / radius * uvScale / 2.0f);

            for (int corner = 0; corner < 4; corner++) {
                final int right = corner == 1 || corner == 2 ? 1 : 0;
                final int bottom = corner >= 2 ? 1 : 0;

                builder.addVertex((float) (origin.x() - camera.x) + (right * 2 - 1) * radius, y, (float) (origin.z() - camera.z) + (bottom * 2 - 1) * radius)
                        .setColor((float) color.x, (float) color.y, (float) color.z, 1.0f)
                        .setUv(u + right * uvScale, v + bottom * uvScale)
                        .setUv1(right, bottom)
                        .setUv2(i, 0)
                        .setNormal(0.0f, 1.0f, 0.0f);
            }
        }

        return builder.buildOrThrow();
    }
}
