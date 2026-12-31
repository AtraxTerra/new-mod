package dev.ryanhcode.sable.sublevel.render;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.ryanhcode.sable.mixinterface.sublevel_render.FlatLightingExtension;
import dev.ryanhcode.sable.compatibility.iris.SableIris;
import dev.ryanhcode.sable.render.dynamic_shade.SableDynamicDirectionalShading;
import dev.ryanhcode.sable.render.dynamic_shade.ShadeDirectionVertexConsumer;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import org.jetbrains.annotations.Nullable;

import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the geometry of sub-level sections. Does the same work as the vanilla section compiler, but leaves the face
 * shading out of the vertex colors and stores the direction of the faces instead, because the faces of a sub-level
 * turn with it.
 */
public final class SubLevelSectionCompiler {

    private final boolean ambientOcclusion;
    private final boolean cutoutLeaves;
    private final boolean dynamicShading;
    private final boolean extended;
    private final BlockStateModelSet blockModels;
    private final FluidStateModelSet fluidModels;
    private final BlockColors blockColors;

    public SubLevelSectionCompiler(final Minecraft minecraft) {
        this.ambientOcclusion = minecraft.options.ambientOcclusion().get();
        this.cutoutLeaves = minecraft.options.cutoutLeaves().get();
        this.extended = SableIris.isPackInUse();
        // A shader pack shades the faces itself, from their normals
        this.dynamicShading = this.extended || SableDynamicDirectionalShading.isEnabled();
        this.blockModels = minecraft.getModelManager().getBlockStateModelSet();
        this.fluidModels = minecraft.getModelManager().getFluidStateModelSet();
        this.blockColors = minecraft.getBlockColors();
    }

    /**
     * @return if the sections are built for a shader pack
     */
    public boolean isExtended() {
        return this.extended;
    }

    /**
     * Compiles a section. Can run on any thread.
     *
     * @param sorting  the point of view for the translucent quads, in section coordinates
     * @param skyLight how much of its own sky light the sub-level gets, from 0 to 1, which only a shader pack needs here
     */
    public Result compile(final SectionPos section, final RenderSectionRegion region, final VertexSorting sorting, final List<AddSectionGeometryEvent.AdditionalSectionRenderer> additionalRenderers, final float skyLight) {
        final Result result = new Result();
        SableIris.setPlainVertices(true);

        try {
            this.compile(section, region, sorting, additionalRenderers, result);

            if (this.extended) {
                result.extend(region, section.origin(), skyLight);
            }
        } catch (final Throwable t) {
            result.close();
            throw t;
        } finally {
            SableIris.setPlainVertices(false);
        }

        return result;
    }

    private void compile(final SectionPos section, final RenderSectionRegion region, final VertexSorting sorting, final List<AddSectionGeometryEvent.AdditionalSectionRenderer> additionalRenderers, final Result result) {
        final BlockPos minPos = section.origin();
        final FlatLightingExtension lighting = (FlatLightingExtension) region;
        final ModelBlockRenderer blockRenderer = new ModelBlockRenderer(this.ambientOcclusion, true, this.blockColors);
        final FluidRenderer fluidRenderer = new FluidRenderer(this.fluidModels);
        final ShadeDirectionVertexConsumer shaded = new ShadeDirectionVertexConsumer();

        final BlockQuadOutput output = (x, y, z, quad, instance) -> this.putQuad(result, shaded, quad.materialInfo().layer(), x, y, z, quad, instance);
        final BlockQuadOutput opaqueOutput = (x, y, z, quad, instance) -> this.putQuad(result, shaded, ChunkSectionLayer.SOLID, x, y, z, quad, instance);
        final FluidRenderer.Output fluidOutput = result::getBuilder;

        BlockModelLighter.enableCaching();
        try {
            for (final BlockPos pos : BlockPos.betweenClosed(minPos, minPos.offset(15, 15, 15))) {
                final BlockState state = region.getBlockState(pos);

                if (state.isAir()) {
                    continue;
                }

                try {
                    if (state.hasBlockEntity()) {
                        final BlockEntity blockEntity = region.getBlockEntity(pos);

                        if (blockEntity != null) {
                            this.addBlockEntity(result, blockEntity);
                        }
                    }

                    final FluidState fluidState = state.getFluidState();
                    if (!fluidState.isEmpty()) {
                        final var customRenderer = this.fluidModels.get(fluidState).customRenderer();

                        if (customRenderer == null || !customRenderer.renderFluid(fluidRenderer, fluidState, region, pos, fluidOutput, state)) {
                            fluidRenderer.tesselate(region, pos, fluidOutput, state, fluidState);
                        }
                    }

                    if (state.getRenderShape() == RenderShape.MODEL) {
                        lighting.sable$setFlatLighting(this.dynamicShading);
                        blockRenderer.tesselateBlock(
                                ModelBlockRenderer.forceOpaque(this.cutoutLeaves, state) ? opaqueOutput : output,
                                SectionPos.sectionRelative(pos.getX()),
                                SectionPos.sectionRelative(pos.getY()),
                                SectionPos.sectionRelative(pos.getZ()),
                                region,
                                pos,
                                state,
                                this.blockModels.get(state),
                                state.getSeed(pos)
                        );
                        lighting.sable$setFlatLighting(false);
                    }
                } catch (final Throwable t) {
                    final CrashReport report = CrashReport.forThrowable(t, "Tesselating block in sub-level");
                    final CrashReportCategory category = report.addCategory("Block being tesselated");
                    CrashReportCategory.populateBlockDetails(category, region, pos, state);
                    throw new ReportedException(report);
                }
            }

            ClientHooks.addAdditionalGeometry(additionalRenderers, result::getBuilder, region, blockRenderer);
        } finally {
            BlockModelLighter.clearCache();
        }

        result.build(sorting);
    }

    /**
     * Flywheel hooks in here to take over the block entities it draws itself.
     */
    private void addBlockEntity(final Result result, final BlockEntity blockEntity) {
        result.blockEntities.add(blockEntity);
    }

    private void putQuad(final Result result, final ShadeDirectionVertexConsumer shaded, final ChunkSectionLayer layer, final float x, final float y, final float z, final net.minecraft.client.resources.model.geometry.BakedQuad quad, final com.mojang.blaze3d.vertex.QuadInstance instance) {
        final BufferBuilder builder = result.getBuilder(layer);

        if (this.dynamicShading && quad.materialInfo().shade()) {
            shaded.set(builder, quad.direction()).putBlockBakedQuad(x, y, z, quad, instance);
        } else {
            builder.putBlockBakedQuad(x, y, z, quad, instance);
        }
    }

    /**
     * Compiled geometry in main memory, to {@link SubLevelSectionMesh#upload upload} and close.
     */
    public static final class Result implements AutoCloseable {
        private static final int INITIAL_BUFFER_SIZE = 16384;

        final Map<ChunkSectionLayer, MeshData> meshes = new EnumMap<>(ChunkSectionLayer.class);
        final List<BlockEntity> blockEntities = new ArrayList<>();
        final Map<ChunkSectionLayer, ByteBuffer> extendedVertices = new EnumMap<>(ChunkSectionLayer.class);
        boolean extended;
        MeshData.@Nullable SortState sortState;

        private final Map<ChunkSectionLayer, ByteBufferBuilder> buffers = new EnumMap<>(ChunkSectionLayer.class);
        private final Map<ChunkSectionLayer, BufferBuilder> builders = new EnumMap<>(ChunkSectionLayer.class);

        private BufferBuilder getBuilder(final ChunkSectionLayer layer) {
            BufferBuilder builder = this.builders.get(layer);

            if (builder == null) {
                final ByteBufferBuilder buffer = new ByteBufferBuilder(INITIAL_BUFFER_SIZE);
                this.buffers.put(layer, buffer);
                // Not the format of the layer: Iris changes it while the level renders, on any thread
                builder = new BufferBuilder(buffer, PrimitiveTopology.QUADS, DefaultVertexFormat.BLOCK);
                this.builders.put(layer, builder);
            }

            return builder;
        }

        private void build(final VertexSorting sorting) {
            for (final Map.Entry<ChunkSectionLayer, BufferBuilder> entry : this.builders.entrySet()) {
                final ChunkSectionLayer layer = entry.getKey();
                final MeshData mesh = entry.getValue().build();

                if (mesh == null) {
                    continue;
                }

                if (layer.translucent()) {
                    this.sortState = mesh.sortQuads(this.buffers.get(layer), sorting);
                }
                this.meshes.put(layer, mesh);
            }
            this.builders.clear();
        }

        private void extend(final RenderSectionRegion region, final BlockPos origin, final float skyLight) {
            this.extended = true;
            this.meshes.forEach((layer, mesh) -> this.extendedVertices.put(layer,
                    SableIris.extend(mesh.vertexBuffer(), mesh.drawState().vertexCount(), region, origin, skyLight)));
        }

        /**
         * @return the vertices to upload, in the format of the shader packs if the mesh is extended
         */
        ByteBuffer vertices(final ChunkSectionLayer layer) {
            return this.extended ? this.extendedVertices.get(layer) : this.meshes.get(layer).vertexBuffer();
        }

        @Override
        public void close() {
            this.extendedVertices.values().forEach(MemoryUtil::memFree);
            this.extendedVertices.clear();
            this.meshes.values().forEach(MeshData::close);
            this.meshes.clear();
            this.buffers.values().forEach(ByteBufferBuilder::close);
            this.buffers.clear();
        }
    }
}
