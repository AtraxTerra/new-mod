package fr.atraxterra.copycats.geometry;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static net.minecraft.core.Direction.DOWN;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.UP;
import static net.minecraft.core.Direction.WEST;

/**
 * How the block a copycat looks like is cut into pieces, so that the borders of its textures stay visible.
 *
 * <p>The pieces of stairs, fences, fence gates, walls and boards come from the copycats of Create: Connected by Lysine
 * (content/copycat, AGPL-3.0). There, they were cut by a model for each block.
 */
public final class Pieces {

    private Pieces() {
    }

    /**
     * Cuts a box out of the corners of the block, like Create does for its copycats
     *
     * @param front the side with the larger half, when the box is an odd number of pixels thick
     */
    public static List<Piece> framed(final Box box, final @Nullable Direction front) {
        List<Piece> pieces = List.of(new Piece(Box.FULL, 0, 0, 0, 0, null));

        for (final Axis axis : Axis.VALUES) {
            final float size = box.size(axis);

            if (size == 16) {
                continue;
            }

            float lower = size / 2;

            if (lower != Math.floor(lower) && size == Math.floor(size)) {
                final boolean frontIsUpper = front == null || front.getAxis() != axis || front.getAxisDirection() == Direction.AxisDirection.POSITIVE;
                lower += frontIsUpper ? -0.5F : 0.5F;
            }

            final List<Piece> cut = new ArrayList<>();

            for (final Piece piece : pieces) {
                if (lower > 0) {
                    cut.add(cut(piece, axis, 0, lower, box.min(axis)));
                }

                if (size > lower) {
                    cut.add(cut(piece, axis, 16 - size + lower, 16, box.max(axis) - 16));
                }
            }

            pieces = cut;
        }

        return pieces;
    }

    private static Piece cut(final Piece piece, final Axis axis, final float min, final float max, final float move) {
        return new Piece(piece.source().with(axis, min, max),
                axis == Axis.X ? move : piece.x(), axis == Axis.Y ? move : piece.y(), axis == Axis.Z ? move : piece.z(), piece.hidden(), piece.slant());
    }

    /**
     * @param target where the piece goes: its lowest corner
     */
    private static Piece piece(final float targetX, final float targetY, final float targetZ, final Box source, final Direction... hidden) {
        return new Piece(source, targetX - source.minX(), targetY - source.minY(), targetZ - source.minZ(), Piece.mask(hidden), null);
    }

    /**
     * One side of a piece alone, which shows the same side of the block even though the piece was not cut from there
     */
    private static Piece face(final Piece piece, final Direction side) {
        final Axis axis = side.getAxis();
        final float shift = Part.border(side) - piece.source().edge(side);
        final float x = axis == Axis.X ? shift : 0, y = axis == Axis.Y ? shift : 0, z = axis == Axis.Z ? shift : 0;
        return new Piece(piece.source().move(x, y, z), piece.x() - x, piece.y() - y, piece.z() - z, Piece.mask(Direction.values()) & ~Piece.mask(side), null);
    }

    /**
     * @param ends the sides of the piece which are visible although it was not cut from there
     */
    private static void add(final List<Piece> pieces, final Turn turn, final Piece piece, final Direction... ends) {
        pieces.add(piece.turned(turn));

        for (final Direction end : ends) {
            pieces.add(face(piece, end).turned(turn));
        }
    }

    private static Box box(final float x, final float y, final float z, final float sizeX, final float sizeY, final float sizeZ) {
        return new Box(x, y, z, x + sizeX, y + sizeY, z + sizeZ);
    }

    /**
     * For the south and the bottom
     */
    public static List<Piece> stairs(final StairsShape shape) {
        return switch (shape) {
            case STRAIGHT -> List.of(
                    piece(0, 0, 0, box(0, 0, 0, 16, 4, 8)),
                    piece(0, 4, 0, box(0, 12, 0, 16, 4, 8)),
                    piece(0, 0, 8, box(0, 0, 8, 16, 8, 8)),
                    piece(0, 8, 8, box(0, 8, 0, 16, 8, 4)),
                    piece(0, 8, 12, box(0, 8, 12, 16, 8, 4)));
            case INNER_LEFT -> List.of(
                    piece(0, 0, 0, box(0, 0, 0, 8, 4, 8)),
                    piece(0, 4, 0, box(0, 12, 0, 8, 4, 8)),
                    piece(0, 0, 8, box(0, 0, 8, 16, 8, 8)),
                    piece(8, 8, 8, box(8, 8, 8, 8, 8, 8)),
                    piece(0, 8, 12, box(0, 8, 12, 8, 8, 4)),
                    piece(0, 8, 8, box(0, 8, 0, 8, 8, 4)),
                    piece(12, 8, 0, box(12, 8, 0, 4, 8, 8)),
                    piece(8, 8, 0, box(0, 8, 0, 4, 8, 8)),
                    piece(8, 0, 0, box(8, 0, 0, 8, 8, 8)));
            case INNER_RIGHT -> List.of(
                    piece(8, 0, 0, box(8, 0, 0, 8, 4, 8)),
                    piece(8, 4, 0, box(8, 12, 0, 8, 4, 8)),
                    piece(0, 0, 8, box(0, 0, 8, 16, 8, 8)),
                    piece(0, 8, 8, box(0, 8, 8, 8, 8, 8)),
                    piece(8, 8, 12, box(8, 8, 12, 8, 8, 4)),
                    piece(8, 8, 8, box(8, 8, 0, 8, 8, 4)),
                    piece(4, 8, 0, box(12, 8, 0, 4, 8, 8)),
                    piece(0, 8, 0, box(0, 8, 0, 4, 8, 8)),
                    piece(0, 0, 0, box(0, 0, 0, 8, 8, 8)));
            case OUTER_LEFT -> List.of(
                    piece(0, 0, 0, box(0, 0, 0, 8, 4, 16)),
                    piece(0, 4, 0, box(0, 12, 0, 8, 4, 16)),
                    piece(8, 0, 0, box(8, 0, 0, 8, 4, 8)),
                    piece(8, 4, 0, box(8, 12, 0, 8, 4, 8)),
                    piece(8, 0, 8, box(8, 0, 8, 8, 8, 8)),
                    piece(12, 8, 12, box(12, 8, 12, 4, 8, 4)),
                    piece(8, 8, 12, box(0, 8, 12, 4, 8, 4)),
                    piece(12, 8, 8, box(12, 8, 0, 4, 8, 4)),
                    piece(8, 8, 8, box(0, 8, 0, 4, 8, 4)));
            case OUTER_RIGHT -> List.of(
                    piece(8, 0, 0, box(8, 0, 0, 8, 4, 16)),
                    piece(8, 4, 0, box(8, 12, 0, 8, 4, 16)),
                    piece(0, 0, 0, box(0, 0, 0, 8, 4, 8)),
                    piece(0, 4, 0, box(0, 12, 0, 8, 4, 8)),
                    piece(0, 0, 8, box(0, 0, 8, 8, 8, 8)),
                    piece(4, 8, 12, box(12, 8, 12, 4, 8, 4)),
                    piece(0, 8, 12, box(0, 8, 12, 4, 8, 4)),
                    piece(4, 8, 8, box(12, 8, 0, 4, 8, 4)),
                    piece(0, 8, 8, box(0, 8, 0, 4, 8, 4)));
        };
    }

    /**
     * @param connected whether there are bars towards a horizontal direction
     */
    public static List<Piece> fence(final Map<Direction, Boolean> connected) {
        final List<Piece> pieces = new ArrayList<>();

        for (final Direction side : Direction.Plane.HORIZONTAL) {
            final Turn turn = Turn.facing(side, false);
            pieces.add(piece(6, 0, 6, box(0, 0, 0, 2, 16, 2)).turned(turn));

            if (!connected.get(side)) {
                continue;
            }

            for (final int height : new int[]{6, 12}) {
                add(pieces, turn, piece(7, height, 10, box(0, 0, 0, 1, 1, 6), NORTH), SOUTH);
                add(pieces, turn, piece(8, height, 10, box(15, 0, 0, 1, 1, 6), NORTH), SOUTH);
                add(pieces, turn, piece(7, height + 1, 10, box(0, 14, 0, 1, 2, 6), NORTH), SOUTH);
                add(pieces, turn, piece(8, height + 1, 10, box(15, 14, 0, 1, 2, 6), NORTH), SOUTH);
            }
        }

        return pieces;
    }

    public static List<Piece> fenceGate(final Direction facing, final boolean open, final boolean inWall) {
        final List<Piece> pieces = new ArrayList<>();
        final Turn turn = Turn.facing(facing, false);
        final int down = inWall ? -3 : 0;

        for (final int x : new int[]{0, 14}) {
            pieces.add(piece(x, 5 + down, 7, box(0, 0, 0, 1, 6, 1)).turned(turn));
            pieces.add(piece(x + 1, 5 + down, 7, box(15, 0, 0, 1, 6, 1)).turned(turn));
            pieces.add(piece(x, 5 + down, 8, box(0, 0, 15, 1, 6, 1)).turned(turn));
            pieces.add(piece(x + 1, 5 + down, 8, box(15, 0, 15, 1, 6, 1)).turned(turn));
            pieces.add(piece(x, 11 + down, 7, box(0, 11, 0, 1, 5, 1)).turned(turn));
            pieces.add(piece(x + 1, 11 + down, 7, box(15, 11, 0, 1, 5, 1)).turned(turn));
            pieces.add(piece(x, 11 + down, 8, box(0, 11, 15, 1, 5, 1)).turned(turn));
            pieces.add(piece(x + 1, 11 + down, 8, box(15, 11, 15, 1, 5, 1)).turned(turn));
        }

        if (open) {
            for (final int door : new int[]{0, 14}) {
                for (final int half : new int[]{0, 1}) {
                    final int x = door + half, from = half * 15;
                    add(pieces, turn, piece(x, 12 + down, 9, box(from, 13, 10, 1, 3, 6)), DOWN);
                    add(pieces, turn, piece(x, 9 + down, 13, box(from, 7, 14, 1, 3, 2)), NORTH);
                    add(pieces, turn, piece(x, 6 + down, 9, box(from, 0, 10, 1, 3, 6)), UP);
                }
            }
        } else {
            for (final Direction side : new Direction[]{facing, facing.getOpposite()}) {
                final Turn half = Turn.facing(side, false);
                add(pieces, half, piece(8, 12 + down, 7, box(0, 13, 0, 6, 3, 1), WEST), DOWN);
                add(pieces, half, piece(8, 9 + down, 7, box(0, 7, 0, 2, 3, 1), WEST), EAST);
                add(pieces, half, piece(8, 6 + down, 7, box(0, 0, 0, 6, 3, 1), WEST), UP);
                add(pieces, half, piece(2, 12 + down, 7, box(10, 13, 0, 6, 3, 1), EAST), DOWN);
                add(pieces, half, piece(6, 9 + down, 7, box(14, 7, 0, 2, 3, 1), EAST), WEST);
                add(pieces, half, piece(2, 6 + down, 7, box(10, 0, 0, 6, 3, 1), EAST), UP);
            }
        }

        return pieces;
    }

    public static List<Piece> wall(final boolean post, final Map<Direction, WallSide> sides) {
        final List<Piece> pieces = new ArrayList<>();

        if (post) {
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                final Turn turn = Turn.facing(side, false);
                pieces.add(piece(4, 0, 4, box(0, 0, 0, 4, 16, 4)).turned(turn));
                addWallSide(pieces, turn, sides.get(side), 12, true);
            }

            return pieces;
        }

        final boolean tall = sides.containsValue(WallSide.TALL);
        final WallSide north = sides.get(NORTH), east = sides.get(EAST);

        // a straight wall is a single piece from one end to the other
        if (sides.get(SOUTH) == north && east == sides.get(WEST) && (north == WallSide.NONE) != (east == WallSide.NONE)) {
            final Turn turn = Turn.facing(north == WallSide.NONE ? WEST : SOUTH, false);

            if (tall) {
                pieces.add(piece(5, 0, 0, box(0, 0, 0, 3, 16, 16)).turned(turn));
                pieces.add(piece(8, 0, 0, box(13, 0, 0, 3, 16, 16)).turned(turn));
            } else {
                pieces.add(piece(5, 0, 0, box(0, 0, 0, 3, 7, 16)).turned(turn));
                pieces.add(piece(8, 0, 0, box(13, 0, 0, 3, 7, 16)).turned(turn));
                pieces.add(piece(5, 7, 0, box(0, 9, 0, 3, 7, 16)).turned(turn));
                pieces.add(piece(8, 7, 0, box(13, 9, 0, 3, 7, 16)).turned(turn));
            }

            return pieces;
        }

        // with a single side, it goes on until the end of the center
        final List<Direction> connected = Direction.Plane.HORIZONTAL.stream().filter(side -> sides.get(side) != WallSide.NONE).toList();
        final Direction extended = connected.size() == 1 ? connected.getFirst() : null;

        if (connected.isEmpty()) {
            return pieces;
        }

        if (extended == null) {
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                final Turn turn = Turn.facing(side, false);
                final WallSide least = tall ? WallSide.TALL : WallSide.LOW;
                final List<Direction> hidden = new ArrayList<>();

                if (sides.get(side.getOpposite()).compareTo(least) >= 0) {
                    hidden.add(NORTH);
                }

                if (sides.get(side.getClockWise()).compareTo(least) >= 0) {
                    hidden.add(WEST);
                }

                final Direction[] covered = hidden.toArray(Direction[]::new);

                if (tall) {
                    pieces.add(piece(5, 0, 5, box(0, 0, 0, 3, 16, 3), covered).turned(turn));
                } else {
                    pieces.add(piece(5, 0, 5, box(0, 0, 0, 3, 7, 3), covered).turned(turn));
                    pieces.add(piece(5, 7, 5, box(0, 9, 0, 3, 7, 3), covered).turned(turn));
                }
            }
        }

        for (final Direction side : Direction.Plane.HORIZONTAL) {
            final boolean extend = side == extended;
            addWallSide(pieces, Turn.facing(side, false), sides.get(side), extend ? 5 : 11, !extend);
        }

        return pieces;
    }

    private static void addWallSide(final List<Piece> pieces, final Turn turn, final WallSide side, final int from, final boolean hideEnd) {
        final Direction[] hidden = hideEnd ? new Direction[]{NORTH} : new Direction[0];
        final int length = 16 - from;

        switch (side) {
            case NONE -> {
            }
            case LOW -> {
                add(pieces, turn, piece(5, 0, from, box(0, 0, 0, 3, 7, length), hidden), SOUTH);
                add(pieces, turn, piece(8, 0, from, box(13, 0, 0, 3, 7, length), hidden), SOUTH);
                add(pieces, turn, piece(5, 7, from, box(0, 9, 0, 3, 7, length), hidden), SOUTH);
                add(pieces, turn, piece(8, 7, from, box(13, 9, 0, 3, 7, length), hidden), SOUTH);
            }
            case TALL -> {
                add(pieces, turn, piece(5, 0, from, box(0, 0, 0, 3, 16, length), hidden), SOUTH);
                add(pieces, turn, piece(8, 0, from, box(13, 0, 0, 3, 16, length), hidden), SOUTH);
            }
        }
    }

    /**
     * Panels of one pixel on some sides of the block. Where two of them meet, only the first one reaches the edge
     */
    public static List<Piece> boards(final Map<Direction, Boolean> sides) {
        final List<Piece> pieces = new ArrayList<>();
        final List<Direction> done = new ArrayList<>();

        for (final Direction side : Direction.values()) {
            if (!sides.get(side)) {
                continue;
            }

            Box box = Box.FULL.slab(side, 1);
            final List<Direction> covered = new ArrayList<>();

            for (final Direction other : done) {
                if (other.getAxis() != side.getAxis()) {
                    final Axis axis = other.getAxis();
                    box = box.with(axis, other.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? 1 : box.min(axis),
                            other.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 15 : box.max(axis));
                    covered.add(other);
                }
            }

            add(pieces, Turn.NONE, new Piece(box, 0, 0, 0, Piece.mask(covered.toArray(Direction[]::new)), null), side.getOpposite());
            done.add(side);
        }

        return pieces;
    }
}
