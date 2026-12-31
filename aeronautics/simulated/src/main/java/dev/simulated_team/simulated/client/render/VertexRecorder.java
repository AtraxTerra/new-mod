package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.joml.Vector3f;

import java.util.Arrays;

/**
 * Keeps vertices to write them later, moved by a pose
 */
public class VertexRecorder implements VertexConsumer, SubmitNodeCollector.CustomGeometryRenderer {

    private static final int COLOR = 1;
    private static final int UV = 1 << 1;
    private static final int UV1 = 1 << 2;
    private static final int UV2 = 1 << 3;
    private static final int NORMAL = 1 << 4;
    private static final int LINE_WIDTH = 1 << 5;

    private static final int FLOATS = 9;
    private static final int INTS = 4;

    private float[] floats = new float[FLOATS * 32];
    private int[] ints = new int[INTS * 32];
    private int vertices;

    public boolean isEmpty() {
        return this.vertices == 0;
    }

    private void setFloat(final int offset, final float value) {
        this.floats[(this.vertices - 1) * FLOATS + offset] = value;
    }

    private VertexConsumer set(final int element) {
        this.ints[(this.vertices - 1) * INTS] |= element;
        return this;
    }

    private VertexConsumer setInt(final int element, final int offset, final int value) {
        this.ints[(this.vertices - 1) * INTS + offset] = value;
        return this.set(element);
    }

    @Override
    public VertexConsumer addVertex(final float x, final float y, final float z) {
        if (this.vertices * FLOATS == this.floats.length) {
            this.floats = Arrays.copyOf(this.floats, this.floats.length * 2);
            this.ints = Arrays.copyOf(this.ints, this.ints.length * 2);
        }

        this.vertices++;
        this.setFloat(0, x);
        this.setFloat(1, y);
        this.setFloat(2, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(final int r, final int g, final int b, final int a) {
        return this.setColor((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255);
    }

    @Override
    public VertexConsumer setColor(final int color) {
        return this.setInt(COLOR, 1, color);
    }

    @Override
    public VertexConsumer setUv(final float u, final float v) {
        this.setFloat(3, u);
        this.setFloat(4, v);
        return this.set(UV);
    }

    @Override
    public VertexConsumer setUv1(final int u, final int v) {
        return this.setInt(UV1, 2, u & 65535 | v << 16);
    }

    @Override
    public VertexConsumer setUv2(final int u, final int v) {
        return this.setInt(UV2, 3, u & 65535 | v << 16);
    }

    @Override
    public VertexConsumer setNormal(final float x, final float y, final float z) {
        this.setFloat(5, x);
        this.setFloat(6, y);
        this.setFloat(7, z);
        return this.set(NORMAL);
    }

    @Override
    public VertexConsumer setLineWidth(final float width) {
        this.setFloat(8, width);
        return this.set(LINE_WIDTH);
    }

    @Override
    public void render(final PoseStack.Pose pose, final VertexConsumer buffer) {
        final Vector3f vector = new Vector3f();

        for (int vertex = 0; vertex < this.vertices; vertex++) {
            final int f = vertex * FLOATS;
            final int i = vertex * INTS;
            final int elements = this.ints[i];

            pose.pose().transformPosition(this.floats[f], this.floats[f + 1], this.floats[f + 2], vector);
            buffer.addVertex(vector.x, vector.y, vector.z);

            if ((elements & COLOR) != 0) {
                buffer.setColor(this.ints[i + 1]);
            }

            if ((elements & UV) != 0) {
                buffer.setUv(this.floats[f + 3], this.floats[f + 4]);
            }

            if ((elements & UV1) != 0) {
                buffer.setOverlay(this.ints[i + 2]);
            }

            if ((elements & UV2) != 0) {
                buffer.setLight(this.ints[i + 3]);
            }

            if ((elements & NORMAL) != 0) {
                pose.transformNormal(this.floats[f + 5], this.floats[f + 6], this.floats[f + 7], vector);
                buffer.setNormal(vector.x, vector.y, vector.z);
            } else {
                // With a shader pack, Iris adds a normal to the formats without one, and it has to be given. It is ignored otherwise
                buffer.setNormal(0.0f, 1.0f, 0.0f);
            }

            if ((elements & LINE_WIDTH) != 0) {
                buffer.setLineWidth(this.floats[f + 8]);
            }
        }
    }
}
