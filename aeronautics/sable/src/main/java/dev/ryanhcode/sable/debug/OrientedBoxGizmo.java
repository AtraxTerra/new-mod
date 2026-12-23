package dev.ryanhcode.sable.debug;

import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.UnaryOperator;

/**
 * Draws the edges of boxes that are not aligned to the axes of the world.
 */
public final class OrientedBoxGizmo {

    private OrientedBoxGizmo() {
    }

    public static void draw(final AABB box, final UnaryOperator<Vec3> transform, final int color) {
        final Vec3[] corners = new Vec3[8];

        for (int i = 0; i < 8; i++) {
            corners[i] = transform.apply(new Vec3((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ));
        }

        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                if ((i & bit) == 0) {
                    Gizmos.line(corners[i], corners[i | bit], color);
                }
            }
        }
    }
}
