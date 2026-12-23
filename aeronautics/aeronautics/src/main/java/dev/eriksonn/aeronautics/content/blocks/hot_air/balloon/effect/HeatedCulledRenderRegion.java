package dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.effect;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.Balloon;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.graph.BalloonLayerData;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.graph.BalloonLayerGraph;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.util.LevelAccelerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

import java.util.Iterator;

/**
 * The inner faces of a balloon
 */
public class HeatedCulledRenderRegion {

    private final LevelAccelerator accelerator;
    private @Nullable Balloon balloon;
    private @Nullable GpuBuffer buffer;
    private int indexCount;
    private Vec3 origin;

    public HeatedCulledRenderRegion(final LevelAccelerator accelerator, final Balloon balloon) {
        this.accelerator = accelerator;
        this.balloon = balloon;
    }

    /**
     * Builds the mesh once
     */
    private void build(final Balloon balloon) {
        final BoundingBox3ic bounds = balloon.getBounds();
        final BlockPos originBlock = new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ());
        final int gridSize = Math.max(bounds.maxX() - bounds.minX(), Math.max(bounds.maxY() - bounds.minY(), bounds.maxZ() - bounds.minZ())) + 1;
        final HeatedCulledRenderRegionBuilder builder = new HeatedCulledRenderRegionBuilder(originBlock, this.accelerator, gridSize);
        final BalloonLayerGraph graph = balloon.getGraph();

        this.origin = Vec3.atLowerCornerOf(originBlock);

        for (int y = graph.getMinY(); y <= graph.getMaxY(); y++) {
            for (final BalloonLayerData layer : graph.getLayersAtY(y)) {
                final Iterator<BlockPos> blocks = layer.blockIterator();

                while (blocks.hasNext()) {
                    final BlockPos pos = blocks.next();
                    builder.add(pos.getX() - originBlock.getX(), pos.getY() - originBlock.getY(), pos.getZ() - originBlock.getZ());
                }
            }
        }

        builder.buildNoGreedy();

        try (final ByteBufferBuilder memory = new ByteBufferBuilder(1024)) {
            final BufferBuilder vertices = new BufferBuilder(memory, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
            builder.render(new Matrix4f(), vertices);

            try (final MeshData mesh = vertices.build()) {
                if (mesh != null) {
                    this.indexCount = mesh.drawState().indexCount();
                    this.buffer = RenderSystem.getDevice().createBuffer(() -> "Balloon", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
                }
            }
        }
    }

    /**
     * @return the vertices, as quads around the origin, or null for none
     */
    @Nullable
    public GpuBuffer getBuffer() {
        if (this.balloon != null) {
            this.build(this.balloon);
            this.balloon = null;
        }

        return this.buffer;
    }

    public int getIndexCount() {
        return this.indexCount;
    }

    /**
     * @return transforms the vertices to the view
     */
    public Matrix4f getTransform(final Matrix4fc view, final Vec3 camera) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(this.origin);
        Vec3 position = this.origin;
        final Quaternionf orientation = new Quaternionf();

        if (subLevel != null) {
            final Pose3dc pose = subLevel.renderPose();
            position = pose.transformPosition(position);
            orientation.set(pose.orientation());
        }

        return new Matrix4f(view)
                .translate((float) (position.x - camera.x), (float) (position.y - camera.y), (float) (position.z - camera.z))
                .rotate(orientation);
    }

    public void free() {
        if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
        }
    }
}
