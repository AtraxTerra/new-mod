package fr.atraxterra.copycats.geometry;

import net.minecraft.core.Direction.Axis;

import java.util.function.BiPredicate;

/**
 * Which of the 16 by 16 pixels of a plane are covered
 */
public record Mask(long a, long b, long c, long d) {
    public static final Mask EMPTY = new Mask(0, 0, 0, 0);
    public static final Mask FULL = new Mask(-1, -1, -1, -1);

    /**
     * @param covered whether a pixel is covered, from its coordinates along the two axes other than the one of the plane, in the order x, y, z
     */
    public static Mask of(final BiPredicate<Integer, Integer> covered) {
        final long[] words = new long[4];

        for (int v = 0; v < 16; v++) {
            for (int u = 0; u < 16; u++) {
                if (covered.test(u, v)) {
                    words[v >> 2] |= 1L << ((v & 3) << 4 | u);
                }
            }
        }

        return new Mask(words[0], words[1], words[2], words[3]);
    }

    /**
     * The pixels which a box touches when seen along an axis
     */
    public static Mask of(final Box box, final Axis axis) {
        final Axis first = axis == Axis.X ? Axis.Y : Axis.X;
        final Axis second = axis == Axis.Z ? Axis.Y : Axis.Z;
        return of((u, v) -> u + 1 > box.min(first) && u < box.max(first) && v + 1 > box.min(second) && v < box.max(second));
    }

    public boolean isEmpty() {
        return (this.a | this.b | this.c | this.d) == 0;
    }

    public Mask or(final Mask other) {
        return new Mask(this.a | other.a, this.b | other.b, this.c | other.c, this.d | other.d);
    }

    public boolean covers(final Mask other) {
        return (other.a & ~this.a) == 0 && (other.b & ~this.b) == 0 && (other.c & ~this.c) == 0 && (other.d & ~this.d) == 0;
    }
}
