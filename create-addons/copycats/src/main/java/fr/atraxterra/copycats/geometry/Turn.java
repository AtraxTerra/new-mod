package fr.atraxterra.copycats.geometry;

import com.zurrtum.create.content.contraptions.StructureTransform;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

import java.util.function.UnaryOperator;

/**
 * A rotation of a block by quarter turns, a mirror, or both: where the east, the top and the south of a block go
 */
public record Turn(Direction east, Direction up, Direction south) {
    public static final Turn NONE = new Turn(Direction.EAST, Direction.UP, Direction.SOUTH);

    public static Turn of(final UnaryOperator<Direction> images) {
        return new Turn(images.apply(Direction.EAST), images.apply(Direction.UP), images.apply(Direction.SOUTH));
    }

    public static Turn of(final Rotation rotation) {
        return of(rotation::rotate);
    }

    public static Turn of(final Mirror mirror) {
        return of(mirror::mirror);
    }

    public static Turn of(final StructureTransform transform) {
        return of(side -> {
            final Direction mirrored = transform.mirrorFacing(side);
            return transform.rotationAxis == null || transform.rotation == null ? mirrored : transform.rotateFacing(mirrored);
        });
    }

    /**
     * From a shape made for the south and the bottom of a block to the one for another direction and maybe the top
     */
    public static Turn facing(final Direction facing, final boolean top) {
        return of(side -> {
            if (side.getAxis().isVertical()) {
                return top ? side.getOpposite() : side;
            }

            Direction turned = side;

            for (int i = 0; i < facing.get2DDataValue(); i++) {
                turned = turned.getClockWise();
            }

            return turned;
        });
    }

    public Direction apply(final Direction side) {
        final Direction image = this.image(side.getAxis());
        return side.getAxisDirection() == AxisDirection.POSITIVE ? image : image.getOpposite();
    }

    private Direction image(final Axis axis) {
        return switch (axis) {
            case X -> this.east;
            case Y -> this.up;
            case Z -> this.south;
        };
    }

    public Box apply(final Box box) {
        Box turned = Box.FULL;

        for (final Axis axis : Axis.VALUES) {
            final Direction image = this.image(axis);
            final boolean positive = image.getAxisDirection() == AxisDirection.POSITIVE;
            turned = turned.with(image.getAxis(), positive ? box.min(axis) : 16 - box.max(axis), positive ? box.max(axis) : 16 - box.min(axis));
        }

        return turned;
    }

    /**
     * @return the coordinate along an axis of a turned movement
     */
    public float apply(final Axis target, final float x, final float y, final float z) {
        for (final Axis axis : Axis.VALUES) {
            final Direction image = this.image(axis);

            if (image.getAxis() == target) {
                final float value = switch (axis) {
                    case X -> x;
                    case Y -> y;
                    case Z -> z;
                };
                return image.getAxisDirection() == AxisDirection.POSITIVE ? value : 0 - value;
            }
        }

        throw new IllegalStateException(this.toString());
    }

    public Turn inverse() {
        return of(side -> {
            for (final Direction source : Direction.values()) {
                if (this.apply(source) == side) {
                    return source;
                }
            }

            throw new IllegalStateException(this.toString());
        });
    }
}
