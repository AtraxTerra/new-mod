package dev.ryanhcode.sable.sublevel.render;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The uploaded geometry of a sub-level section. Only used on the render thread.
 */
public final class SubLevelSectionMesh implements AutoCloseable {

    public static final SubLevelSectionMesh EMPTY = new SubLevelSectionMesh(List.of(), null, false);

    private final Map<ChunkSectionLayer, Layer> layers = new EnumMap<>(ChunkSectionLayer.class);
    private final List<BlockEntity> blockEntities;
    private final MeshData.@Nullable SortState sortState;
    private final boolean extended;

    private SubLevelSectionMesh(final List<BlockEntity> blockEntities, final MeshData.@Nullable SortState sortState, final boolean extended) {
        this.blockEntities = blockEntities;
        this.sortState = sortState;
        this.extended = extended;
    }

    static SubLevelSectionMesh upload(final SubLevelSectionCompiler.Result result) {
        final SubLevelSectionMesh mesh = new SubLevelSectionMesh(result.blockEntities, result.sortState, result.extended);

        for (final Map.Entry<ChunkSectionLayer, MeshData> entry : result.meshes.entrySet()) {
            final ChunkSectionLayer layer = entry.getKey();
            final MeshData data = entry.getValue();
            final GpuBuffer vertices = createBuffer(layer, "vertices", GpuBuffer.USAGE_VERTEX, result.vertices(layer));
            final ByteBuffer indices = data.indexBuffer();

            mesh.layers.put(layer, new Layer(vertices,
                    indices != null ? createBuffer(layer, "indices", GpuBuffer.USAGE_INDEX, indices) : null,
                    data.drawState().indexType(),
                    data.drawState().indexCount()));
        }

        return mesh;
    }

    private static GpuBuffer createBuffer(final ChunkSectionLayer layer, final String name, final int usage, final ByteBuffer data) {
        return RenderSystem.getDevice().createBuffer(() -> "Sub-level " + layer.label() + " " + name, usage, data);
    }

    /**
     * Sorts the translucent quads again for another point of view, in section coordinates.
     */
    void resort(final VertexSorting sorting) {
        final Layer layer = this.layers.get(ChunkSectionLayer.TRANSLUCENT);

        if (layer == null || this.sortState == null) {
            return;
        }

        try (final ByteBufferBuilder builder = new ByteBufferBuilder(Math.max(64, layer.indexCount * layer.indexType.bytes));
             final ByteBufferBuilder.Result indices = this.sortState.buildSortedIndexBuffer(builder, sorting)) {
            if (indices == null) {
                return;
            }

            if (layer.indexBuffer != null) {
                layer.indexBuffer.close();
            }
            layer.indexBuffer = createBuffer(ChunkSectionLayer.TRANSLUCENT, "indices", GpuBuffer.USAGE_INDEX, indices.byteBuffer());
        }
    }

    public @Nullable Layer getLayer(final ChunkSectionLayer layer) {
        return this.layers.get(layer);
    }

    public boolean isEmpty() {
        return this.layers.isEmpty();
    }

    /**
     * @return if the vertices have the format of the shader packs
     */
    public boolean isExtended() {
        return this.extended;
    }

    public List<BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    @Override
    public void close() {
        for (final Layer layer : this.layers.values()) {
            layer.vertexBuffer.close();

            if (layer.indexBuffer != null) {
                layer.indexBuffer.close();
            }
        }
        this.layers.clear();
    }

    public static final class Layer {
        private final GpuBuffer vertexBuffer;
        private final IndexType indexType;
        private final int indexCount;
        private @Nullable GpuBuffer indexBuffer;

        private Layer(final GpuBuffer vertexBuffer, @Nullable final GpuBuffer indexBuffer, final IndexType indexType, final int indexCount) {
            this.vertexBuffer = vertexBuffer;
            this.indexBuffer = indexBuffer;
            this.indexType = indexType;
            this.indexCount = indexCount;
        }

        public GpuBuffer vertexBuffer() {
            return this.vertexBuffer;
        }

        /**
         * @return the sorted indices, or null to use the sequential quad indices
         */
        public @Nullable GpuBuffer indexBuffer() {
            return this.indexBuffer;
        }

        public IndexType indexType() {
            return this.indexType;
        }

        public int indexCount() {
            return this.indexCount;
        }
    }
}
