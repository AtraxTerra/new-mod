package dev.eriksonn.aeronautics.client.render;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.QuadInstance;
import dev.eriksonn.aeronautics.index.AeroTags;
import dev.ryanhcode.sable.mixinterface.sublevel_render.FlatLightingExtension;
import dev.ryanhcode.sable.render.dynamic_shade.SableDynamicDirectionalShading;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The exposed faces of the levitite in a section. They are subdivided, because the shader moves the vertices and
 * evaluates its noise at them.
 */
final class LevititeSection implements AutoCloseable {

    private static final int SUBDIVISIONS = 4;
    private static final LevititeSection EMPTY = new LevititeSection(null, 0);

    private final @Nullable GpuBuffer vertices;
    private final int indexCount;

    private LevititeSection(@Nullable final GpuBuffer vertices, final int indexCount) {
        this.vertices = vertices;
        this.indexCount = indexCount;
    }

    /**
     * @param inSubLevel if the section turns, so that the shading of the faces is up to the shader
     */
    static LevititeSection build(final ClientLevel level, final SectionPos pos, final boolean inSubLevel) {
        final LevelChunk chunk = level.getChunk(pos.x(), pos.z());
        final int index = chunk.getSectionIndexFromSectionY(pos.y());

        if (index < 0 || index >= chunk.getSectionsCount() || !chunk.getSection(index).maybeHas(state -> state.is(AeroTags.BlockTags.LEVITITE))) {
            return EMPTY;
        }

        final Minecraft minecraft = Minecraft.getInstance();
        final boolean dynamicShading = inSubLevel && SableDynamicDirectionalShading.isEnabled();
        final RenderSectionRegion region = new RenderRegionCache().createRegion(level, pos.asLong());
        final ModelBlockRenderer renderer = new ModelBlockRenderer(minecraft.options.ambientOcclusion().get(), true, minecraft.getBlockColors());
        final var models = minecraft.getModelManager().getBlockStateModelSet();
        final BlockPos origin = pos.origin();

        try (final ByteBufferBuilder memory = new ByteBufferBuilder(16384)) {
            final BufferBuilder builder = new BufferBuilder(memory, PrimitiveTopology.QUADS, DefaultVertexFormat.BLOCK);
            BlockModelLighter.enableCaching();
            ((FlatLightingExtension) region).sable$setFlatLighting(dynamicShading);

            try {
                for (final BlockPos block : BlockPos.betweenClosed(origin, origin.offset(15, 15, 15))) {
                    final BlockState state = region.getBlockState(block);

                    if (state.is(AeroTags.BlockTags.LEVITITE)) {
                        renderer.tesselateBlock((x, y, z, quad, instance) -> subdivide(builder, x, y, z, quad, instance, dynamicShading),
                                SectionPos.sectionRelative(block.getX()), SectionPos.sectionRelative(block.getY()), SectionPos.sectionRelative(block.getZ()),
                                region, block, state, models.get(state), state.getSeed(block));
                    }
                }
            } finally {
                ((FlatLightingExtension) region).sable$setFlatLighting(false);
                BlockModelLighter.clearCache();
            }

            try (final MeshData mesh = builder.build()) {
                return mesh == null ? EMPTY : new LevititeSection(
                        RenderSystem.getDevice().createBuffer(() -> "Levitite section", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer()),
                        mesh.drawState().indexCount());
            }
        }
    }

    private static void subdivide(final BufferBuilder builder, final float x, final float y, final float z, final BakedQuad quad, final QuadInstance instance, final boolean dynamicShading) {
        final int face = dynamicShading && quad.materialInfo().shade() ? quad.direction().get3DDataValue() + 1 : 0;

        for (int i = 0; i < SUBDIVISIONS; i++) {
            for (int j = 0; j < SUBDIVISIONS; j++) {
                vertex(builder, x, y, z, quad, instance, face, i, j);
                vertex(builder, x, y, z, quad, instance, face, i + 1, j);
                vertex(builder, x, y, z, quad, instance, face, i + 1, j + 1);
                vertex(builder, x, y, z, quad, instance, face, i, j + 1);
            }
        }
    }

    /**
     * @param i steps from the first vertex to the second one
     * @param j steps from the first vertex to the last one
     */
    private static void vertex(final BufferBuilder builder, final float x, final float y, final float z, final BakedQuad quad, final QuadInstance instance, final int face, final int i, final int j) {
        final float s = (float) i / SUBDIVISIONS;
        final float t = (float) j / SUBDIVISIONS;
        final Vector3f position = new Vector3f();
        float red = 0.0f;
        float green = 0.0f;
        float blue = 0.0f;
        float u = 0.0f;
        float v = 0.0f;
        float blockLight = 0.0f;
        float skyLight = 0.0f;

        for (int corner = 0; corner < BakedQuad.VERTEX_COUNT; corner++) {
            final float weight = (corner == 1 || corner == 2 ? s : 1.0f - s) * (corner >= 2 ? t : 1.0f - t);
            final int color = instance.getColor(corner);
            final int light = instance.getLightCoordsWithEmission(corner, quad.materialInfo().lightEmission());
            final long uv = quad.packedUV(corner);

            position.fma(weight, quad.position(corner));
            red += weight * ARGB.red(color);
            green += weight * ARGB.green(color);
            blue += weight * ARGB.blue(color);
            u += weight * UVPair.unpackU(uv);
            v += weight * UVPair.unpackV(uv);
            blockLight += weight * LightCoordsUtil.smoothBlock(light);
            skyLight += weight * LightCoordsUtil.smoothSky(light);
        }

        builder.addVertex(position.x + x, position.y + y, position.z + z)
                .setColor(Math.round(red), Math.round(green), Math.round(blue), 255)
                .setUv(u, v)
                .setUv2(Mth.clamp(Math.round(blockLight), 0, 0xFF) | face << 8, Mth.clamp(Math.round(skyLight), 0, 0xFF));
    }

    boolean isEmpty() {
        return this.vertices == null;
    }

    GpuBuffer vertices() {
        return this.vertices;
    }

    int indexCount() {
        return this.indexCount;
    }

    @Override
    public void close() {
        if (this.vertices != null) {
            this.vertices.close();
        }
    }
}
