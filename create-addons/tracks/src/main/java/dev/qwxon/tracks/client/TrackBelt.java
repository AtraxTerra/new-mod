package dev.qwxon.tracks.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Draws the belt of a track, which runs along X and is as wide as Z: a band, with a narrower one inside.
 */
public final class TrackBelt {
    /** how thick the band is; the wheels stand on the one inside */
    public static final double BAND = 2.0 / 16.0;
    private static final double INSIDE = 1.0 / 16.0;
    private static final float INSIDE_WIDTH = 10.8F / 15.0F;

    private final PoseStack.Pose pose;
    private final VertexConsumer buffer;
    private final TextureAtlasSprite sprite;
    private final int light;
    private final float half;

    /**
     * @param sprite two blocks of the belt on top of each other
     * @param width  in blocks
     */
    public TrackBelt(final PoseStack.Pose pose, final VertexConsumer buffer, final TextureAtlasSprite sprite, final int light, final float width) {
        this.pose = pose;
        this.buffer = buffer;
        this.sprite = sprite;
        this.light = light;
        this.half = width / 2.0F;
    }

    /**
     * @param start where the texture starts, in blocks; it repeats every block
     */
    public void draw(final TrackPath.Point from, final TrackPath.Point to, final double start, final double length) {
        final float v0 = (float) (start - Math.floor(start)) / 2.0F;
        final float v1 = v0 + (float) length / 2.0F;
        final float inside = this.half * INSIDE_WIDTH;
        final Edge a = new Edge(from, v0);
        final Edge b = new Edge(to, v1);

        // the band: outside, inside and sides
        this.along(a, b, BAND, this.half, 1, -this.half, 15);
        this.along(a, b, 0.0, -this.half, 1, this.half, 15);
        this.side(a, b, 0.0, BAND, -this.half, 0, 2);
        this.side(a, b, 0.0, BAND, this.half, 16, 14);

        // the one the wheels run on
        this.along(a, b, -INSIDE, -inside, 4, inside, 12);
        this.side(a, b, -INSIDE, 0.0, -inside, 3, 3.95F);
        this.side(a, b, -INSIDE, 0.0, inside, 13, 12.05F);
    }

    private record Edge(double x, double y, double outX, double outY, float v) {
        private Edge(final TrackPath.Point point, final float v) {
            this(point.x(), point.y(), Math.sin(point.angle()), -Math.cos(point.angle()), v);
        }
    }

    /**
     * A face along the belt, seen from outside when the first side is on the right
     */
    private void along(final Edge a, final Edge b, final double out, final float z0, final float u0, final float z1, final float u1) {
        final float sign = Math.signum(z0);
        final float x = (float) (a.outX() + b.outX()) * sign;
        final float y = (float) (a.outY() + b.outY()) * sign;
        final float length = (float) Math.sqrt(x * x + y * y);
        this.vertex(a, out, z0, u0, x / length, y / length, 0.0F);
        this.vertex(a, out, z1, u1, x / length, y / length, 0.0F);
        this.vertex(b, out, z1, u1, x / length, y / length, 0.0F);
        this.vertex(b, out, z0, u0, x / length, y / length, 0.0F);
    }

    private void side(final Edge a, final Edge b, final double in, final double out, final float z, final float uIn, final float uOut) {
        final float normal = Math.signum(z);
        final Edge first = z > 0.0F ? a : b;
        final Edge second = z > 0.0F ? b : a;
        this.vertex(first, in, z, uIn, 0.0F, 0.0F, normal);
        this.vertex(first, out, z, uOut, 0.0F, 0.0F, normal);
        this.vertex(second, out, z, uOut, 0.0F, 0.0F, normal);
        this.vertex(second, in, z, uIn, 0.0F, 0.0F, normal);
    }

    private void vertex(final Edge edge, final double out, final float z, final float u, final float normalX, final float normalY, final float normalZ) {
        this.buffer.addVertex(this.pose, (float) (edge.x() + edge.outX() * out), (float) (edge.y() + edge.outY() * out), z)
                .setColor(-1)
                .setUv(this.sprite.getU(u / 16.0F), this.sprite.getV(edge.v()))
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(this.light)
                .setNormal(this.pose, normalX, normalY, normalZ);
    }
}
