package com.ldtteam.structurize.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Arrays;

/**
 * Vertices tesselated once and drawn every frame.
 */
public class RecordedGeometry implements VertexConsumer
{
    private static final int POS_STRIDE = 3;
    private static final int UV_STRIDE = 2;
    private static final int NORMAL_STRIDE = 3;

    private float[] positions = new float[256 * POS_STRIDE];
    private float[] uvs = new float[256 * UV_STRIDE];
    private float[] normals = new float[256 * NORMAL_STRIDE];
    private int[] colors = new int[256];
    private int[] lights = new int[256];
    private int size = 0;

    private float offsetX;
    private float offsetY;
    private float offsetZ;

    /**
     * @param x added to all following vertices, same for y and z
     */
    public RecordedGeometry setOffset(final float x, final float y, final float z)
    {
        offsetX = x;
        offsetY = y;
        offsetZ = z;
        return this;
    }

    public boolean isEmpty()
    {
        return size == 0;
    }

    /**
     * Drops vertices added after given state, used when tesselation of one block fails.
     */
    public void truncate(final int newSize)
    {
        size = Math.min(size, newSize);
    }

    public int size()
    {
        return size;
    }

    /**
     * Emits all recorded vertices.
     *
     * @param alpha multiplier of the recorded alpha
     */
    public void emit(final PoseStack.Pose pose, final VertexConsumer output, final float alpha)
    {
        final Matrix4f matrix = pose.pose();
        final Vector3f pos = new Vector3f();
        final Vector3f normal = new Vector3f();

        for (int i = 0; i < size; i++)
        {
            matrix.transformPosition(positions[i * POS_STRIDE], positions[i * POS_STRIDE + 1], positions[i * POS_STRIDE + 2], pos);
            pose.transformNormal(normals[i * NORMAL_STRIDE], normals[i * NORMAL_STRIDE + 1], normals[i * NORMAL_STRIDE + 2], normal);

            final int color = colors[i];
            output.addVertex(pos.x(), pos.y(), pos.z())
                .setColor(alpha >= 1.0f ? color : ARGB.color((int) (ARGB.alpha(color) * alpha), color))
                .setUv(uvs[i * UV_STRIDE], uvs[i * UV_STRIDE + 1])
                .setLight(lights[i])
                .setNormal(normal.x(), normal.y(), normal.z());
        }
    }

    @Override
    public VertexConsumer addVertex(final float x, final float y, final float z)
    {
        if (size == colors.length)
        {
            final int capacity = size * 2;
            positions = Arrays.copyOf(positions, capacity * POS_STRIDE);
            uvs = Arrays.copyOf(uvs, capacity * UV_STRIDE);
            normals = Arrays.copyOf(normals, capacity * NORMAL_STRIDE);
            colors = Arrays.copyOf(colors, capacity);
            lights = Arrays.copyOf(lights, capacity);
        }

        positions[size * POS_STRIDE] = x + offsetX;
        positions[size * POS_STRIDE + 1] = y + offsetY;
        positions[size * POS_STRIDE + 2] = z + offsetZ;
        // buffer might be reused after truncate
        colors[size] = -1;
        lights[size] = LightCoordsUtil.FULL_BRIGHT;
        size++;
        return this;
    }

    @Override
    public VertexConsumer setColor(final int r, final int g, final int b, final int a)
    {
        return setColor(ARGB.color(a, r, g, b));
    }

    @Override
    public VertexConsumer setColor(final int color)
    {
        colors[size - 1] = color;
        return this;
    }

    @Override
    public VertexConsumer setUv(final float u, final float v)
    {
        uvs[(size - 1) * UV_STRIDE] = u;
        uvs[(size - 1) * UV_STRIDE + 1] = v;
        return this;
    }

    @Override
    public VertexConsumer setUv1(final int u, final int v)
    {
        // blocks have no overlay
        return this;
    }

    @Override
    public VertexConsumer setUv2(final int u, final int v)
    {
        lights[size - 1] = u & 0xffff | v << 16;
        return this;
    }

    @Override
    public VertexConsumer setNormal(final float x, final float y, final float z)
    {
        normals[(size - 1) * NORMAL_STRIDE] = x;
        normals[(size - 1) * NORMAL_STRIDE + 1] = y;
        normals[(size - 1) * NORMAL_STRIDE + 2] = z;
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(final float width)
    {
        return this;
    }
}
