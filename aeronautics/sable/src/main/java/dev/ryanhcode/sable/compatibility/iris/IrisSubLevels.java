package dev.ryanhcode.sable.compatibility.iris;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderPipelines;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderState;
import dev.ryanhcode.sable.sublevel.render.SubLevelSection;
import dev.ryanhcode.sable.sublevel.render.SubLevelSectionMesh;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.vertices.ExtendedDataHelper;
import net.irisshaders.iris.vertices.ImmediateState;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import net.irisshaders.iris.vertices.NormI8;
import net.irisshaders.iris.vertices.NormalHelper;
import net.irisshaders.iris.vertices.views.QuadView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The part of {@link SableIris} that needs the classes of Iris.
 */
final class IrisSubLevels {

    static final Map<ChunkSectionLayer, RenderPipeline> PIPELINES = createPipelines();

    private static final Vector4f WHITE = new Vector4f(1.0f, 1.0f, 1.0f, 1.0f);
    private static final Vector3f NO_OFFSET = new Vector3f();
    private static final Matrix4f IDENTITY = new Matrix4f();

    private IrisSubLevels() {
    }

    private static Map<ChunkSectionLayer, RenderPipeline> createPipelines() {
        final Map<ChunkSectionLayer, RenderPipeline> pipelines = new EnumMap<>(ChunkSectionLayer.class);

        for (final ChunkSectionLayer layer : ChunkSectionLayer.values()) {
            final RenderPipeline plain = SubLevelRenderPipelines.get(layer);
            pipelines.put(layer, plain.toBuilder()
                    .withLocation(plain.getLocation().withSuffix("_extended"))
                    // toBuilder forgets how the colors are blended
                    .withColorTargetState(plain.getColorTargetState())
                    .withVertexBinding(0, IrisVertexFormats.TERRAIN)
                    .withShaderDefine("EXTENDED_VERTICES")
                    .build());
        }

        return pipelines;
    }

    static boolean isPackInUse() {
        return Iris.isPackInUseQuick();
    }

    static void init() {
        IrisApi.getInstance().registerShadowRenderCallback((modelView, projection, x, y, z, partialTick) -> {
            final List<SubLevelRenderState> states = SubLevelRenderDispatcher.get().extractShadows(new Vec3(x, y, z));

            if (!states.isEmpty()) {
                final RenderTarget target = ChunkSectionLayerGroup.OPAQUE.outputTarget();
                render(states, ChunkSectionLayerGroup.OPAQUE, modelView, target.getColorTextureView(), target.getDepthTextureView(), Minecraft.getInstance().levelRenderer.chunkLayerSampler);
            }
        });
    }

    static void setPlainVertices(final boolean plain) {
        ImmediateState.skipExtension.set(plain);
    }

    private static RenderPipeline getPipeline(final ChunkSectionLayer layer) {
        return switch (layer) {
            case SOLID -> RenderPipelines.SOLID_BLOCK;
            case CUTOUT -> RenderPipelines.CUTOUT_BLOCK;
            case TRANSLUCENT -> RenderPipelines.TRANSLUCENT_BLOCK;
        };
    }

    static void render(final List<SubLevelRenderState> states, final ChunkSectionLayerGroup group, final Matrix4fc view, final GpuTextureView color, final GpuTextureView depth, final GpuSampler sampler) {
        final Minecraft minecraft = Minecraft.getInstance();
        final GpuTextureView atlas = minecraft.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView();
        final GpuTextureView lightmap = minecraft.gameRenderer.lightmap();
        final Matrix4fStack stack = RenderSystem.getModelViewStack();

        for (final SubLevelRenderState state : states) {
            final Matrix4f modelView = new Matrix4f(view).mul(state.transform());

            // Iris takes the matrix of the normals from there, once per program and per pass
            stack.pushMatrix();
            stack.set(modelView);

            try {
                for (final ChunkSectionLayer layer : group.layers()) {
                    renderLayer(state, layer, modelView, atlas, lightmap, color, depth, sampler);
                }
            } finally {
                stack.popMatrix();
            }
        }
    }

    private static void renderLayer(final SubLevelRenderState state, final ChunkSectionLayer layer, final Matrix4f modelView, final GpuTextureView atlas, final GpuTextureView lightmap, final GpuTextureView color, final GpuTextureView depth, final GpuSampler sampler) {
        final List<SubLevelSectionMesh.Layer> geometries = new ArrayList<>();
        final List<DynamicUniforms.Transform> transforms = new ArrayList<>();
        final List<SubLevelSection> sections = state.sections();
        int maxSequentialIndices = 0;

        for (int i = 0; i < sections.size(); i++) {
            // Sections are sorted from near to far
            final SubLevelSection section = sections.get(layer.translucent() ? sections.size() - 1 - i : i);
            final SubLevelSectionMesh.Layer geometry = section.mesh().getLayer(layer);

            if (geometry == null || !section.mesh().isExtended()) {
                continue;
            }

            geometries.add(geometry);
            transforms.add(new DynamicUniforms.Transform(new Matrix4f(modelView).translate(
                    section.pos().minBlockX() - state.originX(),
                    section.pos().minBlockY() - state.originY(),
                    section.pos().minBlockZ() - state.originZ()), WHITE, NO_OFFSET, IDENTITY));

            if (geometry.indexBuffer() == null) {
                maxSequentialIndices = Math.max(maxSequentialIndices, geometry.indexCount());
            }
        }

        if (geometries.isEmpty()) {
            return;
        }

        final GpuBufferSlice[] uniforms = RenderSystem.getDynamicUniforms().writeTransforms(transforms.toArray(DynamicUniforms.Transform[]::new));
        final RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        final GpuBuffer sequentialIndices = maxSequentialIndices == 0 ? null : sequential.getBuffer(maxSequentialIndices);
        final IndexType sequentialType = maxSequentialIndices == 0 ? null : sequential.type();

        try (final RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Sub-level " + layer.label(), color, Optional.empty(), depth, OptionalDouble.empty())) {
            pass.setPipeline(getPipeline(layer));
            RenderSystem.bindDefaultUniforms(pass);
            pass.bindTexture("Sampler0", atlas, sampler);
            pass.bindTexture("Sampler2", lightmap, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));

            for (int i = 0; i < geometries.size(); i++) {
                final SubLevelSectionMesh.Layer geometry = geometries.get(i);
                pass.setUniform("DynamicTransforms", uniforms[i]);
                pass.setVertexBuffer(0, geometry.vertexBuffer().slice());

                if (geometry.indexBuffer() != null) {
                    pass.setIndexBuffer(geometry.indexBuffer(), geometry.indexType());
                } else {
                    pass.setIndexBuffer(sequentialIndices, sequentialType);
                }
                pass.drawIndexed(geometry.indexCount(), 1, 0, 0, 0);
            }
        }
    }

    static ByteBuffer extend(final ByteBuffer vertices, final int count, final BlockAndTintGetter region, final BlockPos origin, final float skyLight) {
        final VertexFormat plain = DefaultVertexFormat.BLOCK;
        final VertexFormat extended = IrisVertexFormats.TERRAIN;
        final int colorOffset = IrisVertexFormats.getOffset(extended, "Color");
        final int uvOffset = IrisVertexFormats.getOffset(extended, "UV0");
        final int lightOffset = IrisVertexFormats.getOffset(extended, "UV2");
        final int normalOffset = IrisVertexFormats.getOffset(extended, "Normal");
        final int blockOffset = IrisVertexFormats.getOffset(extended, IrisVertexFormats.ENTITY_ATTRIBUTE);
        final int midUvOffset = IrisVertexFormats.getOffset(extended, IrisVertexFormats.MID_TEXTURE_ATTRIBUTE);
        final int tangentOffset = IrisVertexFormats.getOffset(extended, IrisVertexFormats.TANGENT_ATTRIBUTE);
        final int midBlockOffset = IrisVertexFormats.getOffset(extended, IrisVertexFormats.MID_BLOCK_ATTRIBUTE);

        final Quad quad = new Quad(MemoryUtil.memAddress(vertices), plain);
        final ByteBuffer result = MemoryUtil.memAlloc(count * extended.getVertexSize());
        final Object2IntMap<BlockState> blockIds = WorldRenderingSettings.INSTANCE.getBlockStateIds();
        final Vector3f normal = new Vector3f();
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        long out = MemoryUtil.memAddress(result);

        for (int first = 0; first + 3 < count; first += 4) {
            quad.first = first;
            NormalHelper.computeFaceNormal(normal, quad);
            final int packedNormal = NormI8.pack(normal.x, normal.y, normal.z, 0.0f);
            final int tangent = NormalHelper.computeTangent(normal.x, normal.y, normal.z, quad);
            final float midU = (quad.u(0) + quad.u(1) + quad.u(2) + quad.u(3)) * 0.25f;
            final float midV = (quad.v(0) + quad.v(1) + quad.v(2) + quad.v(3)) * 0.25f;

            // The block is the one just behind the middle of the quad
            final int blockX = Mth.floor((quad.x(0) + quad.x(1) + quad.x(2) + quad.x(3)) * 0.25f - normal.x * 0.01f);
            final int blockY = Mth.floor((quad.y(0) + quad.y(1) + quad.y(2) + quad.y(3)) * 0.25f - normal.y * 0.01f);
            final int blockZ = Mth.floor((quad.z(0) + quad.z(1) + quad.z(2) + quad.z(3)) * 0.25f - normal.z * 0.01f);
            final BlockState block = region.getBlockState(pos.setWithOffset(origin, blockX, blockY, blockZ));
            final int blockId = blockIds == null ? -1 : blockIds.getInt(block);
            final int emission = block.getLightEmission(region, pos);

            for (int i = 0; i < 4; i++) {
                final int light = quad.light(i);
                final int sky = Math.round((light >>> 16 & 0xFF) * skyLight);

                MemoryUtil.memPutFloat(out, quad.x(i));
                MemoryUtil.memPutFloat(out + 4, quad.y(i));
                MemoryUtil.memPutFloat(out + 8, quad.z(i));
                MemoryUtil.memPutInt(out + colorOffset, quad.color(i));
                MemoryUtil.memPutFloat(out + uvOffset, quad.u(i));
                MemoryUtil.memPutFloat(out + uvOffset + 4, quad.v(i));
                // Without the direction of the face, that the terrain shader of the sub-levels expects in the high byte
                MemoryUtil.memPutInt(out + lightOffset, light & 0xFF | sky << 16);
                MemoryUtil.memPutInt(out + normalOffset, packedNormal);
                MemoryUtil.memPutShort(out + blockOffset, (short) blockId);
                MemoryUtil.memPutShort(out + blockOffset + 2, ExtendedDataHelper.BLOCK_RENDER_TYPE);
                MemoryUtil.memPutFloat(out + midUvOffset, midU);
                MemoryUtil.memPutFloat(out + midUvOffset + 4, midV);
                MemoryUtil.memPutInt(out + tangentOffset, tangent);
                MemoryUtil.memPutInt(out + midBlockOffset, ExtendedDataHelper.packMidBlock(blockX + 0.5f - quad.x(i), blockY + 0.5f - quad.y(i), blockZ + 0.5f - quad.z(i)));
                MemoryUtil.memPutByte(out + midBlockOffset + 3, (byte) emission);
                out += extended.getVertexSize();
            }
        }

        return result;
    }

    /**
     * Four vertices in the block format of the game.
     */
    private static final class Quad implements QuadView {
        private final long address;
        private final int size;
        private final int color;
        private final int uv;
        private final int light;
        private int first;

        private Quad(final long address, final VertexFormat format) {
            this.address = address;
            this.size = format.getVertexSize();
            this.color = IrisVertexFormats.getOffset(format, "Color");
            this.uv = IrisVertexFormats.getOffset(format, "UV0");
            this.light = IrisVertexFormats.getOffset(format, "UV2");
        }

        private long vertex(final int index) {
            return this.address + (long) (this.first + index) * this.size;
        }

        @Override
        public float x(final int index) {
            return MemoryUtil.memGetFloat(this.vertex(index));
        }

        @Override
        public float y(final int index) {
            return MemoryUtil.memGetFloat(this.vertex(index) + 4);
        }

        @Override
        public float z(final int index) {
            return MemoryUtil.memGetFloat(this.vertex(index) + 8);
        }

        @Override
        public float u(final int index) {
            return MemoryUtil.memGetFloat(this.vertex(index) + this.uv);
        }

        @Override
        public float v(final int index) {
            return MemoryUtil.memGetFloat(this.vertex(index) + this.uv + 4);
        }

        private int color(final int index) {
            return MemoryUtil.memGetInt(this.vertex(index) + this.color);
        }

        private int light(final int index) {
            return MemoryUtil.memGetInt(this.vertex(index) + this.light);
        }
    }
}
