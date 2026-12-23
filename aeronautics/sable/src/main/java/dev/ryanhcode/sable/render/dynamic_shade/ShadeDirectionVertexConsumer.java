package dev.ryanhcode.sable.render.dynamic_shade;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;

/**
 * Stores the direction of a face in the unused high byte of its block light, for the sub-level terrain shader.
 */
public final class ShadeDirectionVertexConsumer implements VertexConsumer {

    private VertexConsumer delegate;
    private int mask;

    public ShadeDirectionVertexConsumer set(final VertexConsumer delegate, final Direction direction) {
        this.delegate = delegate;
        this.mask = (direction.get3DDataValue() + 1) << 8;
        return this;
    }

    @Override
    public void addVertex(final float x, final float y, final float z, final int color, final float u, final float v, final int overlayCoords, final int lightCoords, final float nx, final float ny, final float nz) {
        this.delegate.addVertex(x, y, z, color, u, v, overlayCoords, lightCoords | this.mask, nx, ny, nz);
    }

    @Override
    public VertexConsumer addVertex(final float x, final float y, final float z) {
        this.delegate.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(final int r, final int g, final int b, final int a) {
        this.delegate.setColor(r, g, b, a);
        return this;
    }

    @Override
    public VertexConsumer setColor(final int color) {
        this.delegate.setColor(color);
        return this;
    }

    @Override
    public VertexConsumer setUv(final float u, final float v) {
        this.delegate.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(final int u, final int v) {
        this.delegate.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(final int u, final int v) {
        this.delegate.setUv2(u | this.mask, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(final float x, final float y, final float z) {
        this.delegate.setNormal(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(final float width) {
        this.delegate.setLineWidth(width);
        return this;
    }
}
