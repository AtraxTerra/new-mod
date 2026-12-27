package fr.atraxterra.copycats.geometry;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * What one material covers in a copycat
 */
public final class Part {
    /**
     * A block which is not cut at all
     */
    public static final Part FULL = of(0, Box.FULL);
    private static final int SLOPE_STEPS = 8;

    private final int slot;
    private final List<Piece> pieces;
    private final List<Box> boxes;
    private final @Nullable Slant slant;
    private final Mask[] outlines = new Mask[6];
    private final Mask[] covers = new Mask[6];

    /**
     * @param slot   the number of the material in the block entity
     * @param pieces what is cut from the block it looks like
     * @param boxes  the solid boxes
     */
    public Part(final int slot, final List<Piece> pieces, final List<Box> boxes) {
        this.slot = slot;
        this.pieces = List.copyOf(pieces);
        this.boxes = List.copyOf(boxes);
        this.slant = pieces.size() == 1 ? pieces.getFirst().slant() : null;

        for (final Direction side : Direction.values()) {
            this.outlines[side.get3DDataValue()] = this.makeOutline(side);
            this.covers[side.get3DDataValue()] = this.makeCover(side);
        }
    }

    /**
     * A single box, cut out of the borders of the block
     */
    public static Part of(final int slot, final Box box) {
        return new Part(slot, Pieces.framed(box, null), List.of(box));
    }

    /**
     * The whole block, cut along a slanted plane
     */
    public static Part of(final int slot, final Slant slant) {
        final List<Box> boxes = new ArrayList<>();
        final float length = 16F / SLOPE_STEPS;

        for (int step = 0; step < SLOPE_STEPS; step++) {
            // each step is as high as the middle of the slope above it
            final Box column = Box.FULL.slab(slant.top().getOpposite(), slant.height((step + 0.5F) * length));
            final float from = Slant.towards(slant.rise(), step * length), to = Slant.towards(slant.rise(), (step + 1) * length);
            boxes.add(column.with(slant.rise().getAxis(), Math.min(from, to), Math.max(from, to)));
        }

        return new Part(slot, List.of(new Piece(Box.FULL, 0, 0, 0, 0, slant)), boxes);
    }

    public Part turned(final Turn turn) {
        return new Part(this.slot, this.pieces.stream().map(piece -> piece.turned(turn)).toList(), this.boxes.stream().map(turn::apply).toList());
    }

    public int slot() {
        return this.slot;
    }

    public List<Piece> pieces() {
        return this.pieces;
    }

    public List<Box> boxes() {
        return this.boxes;
    }

    /**
     * Whether it is a single box, so that its sides are where one can tell without looking at each piece
     */
    private boolean isBox() {
        return this.boxes.size() == 1 && this.slant == null;
    }

    /**
     * Where the side of this part is along the axis of the direction. Only a box has sides inside of the block
     */
    public float edge(final Direction side) {
        return this.isBox() ? this.boxes.getFirst().edge(side) : border(side);
    }

    public static float border(final Direction side) {
        return side.getAxisDirection() == AxisDirection.POSITIVE ? 16 : 0;
    }

    /**
     * What touches the plane of the given side
     */
    public Mask outline(final Direction side) {
        return this.outlines[side.get3DDataValue()];
    }

    /**
     * What entirely covers the border of the block on the given side
     */
    public Mask cover(final Direction side) {
        return this.covers[side.get3DDataValue()];
    }

    private Mask makeOutline(final Direction side) {
        if (this.slant != null) {
            return slantedMask(this.slant, side, true);
        }

        final float edge = this.edge(side);
        Mask mask = Mask.EMPTY;

        for (final Box box : this.boxes) {
            if (box.edge(side) == edge) {
                mask = mask.or(Mask.of(box, side.getAxis()));
            }
        }

        return mask;
    }

    private Mask makeCover(final Direction side) {
        if (this.slant != null) {
            return slantedMask(this.slant, side, false);
        }

        return this.edge(side) == border(side) ? this.outline(side) : Mask.EMPTY;
    }

    /**
     * @param outline whether to count the pixels which are only partly covered
     */
    private static Mask slantedMask(final Slant slant, final Direction side, final boolean outline) {
        final float border = border(side);
        return Mask.of((u, v) -> {
            // the nearest and the furthest corner of the pixel, as heights and as distances on the way up
            final float[] height = range(slant.top(), side.getAxis(), border, u, v);
            final float[] along = range(slant.rise(), side.getAxis(), border, u, v);
            return outline ? height[0] < slant.height(along[1]) : height[1] <= slant.height(along[0]);
        });
    }

    /**
     * The smallest and the largest distance of a pixel of a plane from the side opposite to the given one
     */
    private static float[] range(final Direction side, final Axis plane, final float border, final int u, final int v) {
        final Axis axis = side.getAxis();
        final float from, to;

        if (axis == plane) {
            from = to = border;
        } else {
            from = axis == (plane == Axis.X ? Axis.Y : Axis.X) ? u : v;
            to = from + 1;
        }

        final float first = Slant.towards(side, from), second = Slant.towards(side, to);
        return new float[]{Math.min(first, second), Math.max(first, second)};
    }

    /**
     * The corners, whatever the slot is: the same for two parts which look the same
     */
    public List<Integer> corners() {
        final TreeSet<Integer> corners = new TreeSet<>();

        if (this.slant == null) {
            for (final Box box : this.boxes) {
                for (int i = 0; i < 8; i++) {
                    corners.add(corner((i & 1) == 0 ? box.minX() : box.maxX(), (i & 2) == 0 ? box.minY() : box.maxY(), (i & 4) == 0 ? box.minZ() : box.maxZ()));
                }
            }
        } else {
            for (int i = 0; i < 8; i++) {
                final float along = (i & 2) == 0 ? 16 : 0;
                final float[] point = new float[3];
                point[this.slant.top().getAxis().ordinal()] = Slant.towards(this.slant.top(), (i & 1) == 0 ? this.slant.height(along) : 0);
                point[this.slant.rise().getAxis().ordinal()] = Slant.towards(this.slant.rise(), along);
                point[this.slant.sideways().ordinal()] = (i & 4) == 0 ? 0 : 16;
                corners.add(corner(point[0], point[1], point[2]));
            }
        }

        return List.copyOf(corners);
    }

    private static int corner(final float x, final float y, final float z) {
        return Math.round(x * 2) << 12 | Math.round(y * 2) << 6 | Math.round(z * 2);
    }
}
