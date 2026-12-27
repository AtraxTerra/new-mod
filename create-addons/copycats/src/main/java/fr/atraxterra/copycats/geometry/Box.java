package fr.atraxterra.copycats.geometry;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A box inside of a block, in pixels.
 */
public record Box(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
    public static final Box FULL = new Box(0, 0, 0, 16, 16, 16);

    public float min(final Axis axis) {
        return switch (axis) {
            case X -> this.minX;
            case Y -> this.minY;
            case Z -> this.minZ;
        };
    }

    public float max(final Axis axis) {
        return switch (axis) {
            case X -> this.maxX;
            case Y -> this.maxY;
            case Z -> this.maxZ;
        };
    }

    public float size(final Axis axis) {
        return this.max(axis) - this.min(axis);
    }

    /**
     * Where the side of this box is, along the axis of the direction
     */
    public float edge(final Direction side) {
        return side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? this.max(side.getAxis()) : this.min(side.getAxis());
    }

    public Box with(final Axis axis, final float min, final float max) {
        return switch (axis) {
            case X -> new Box(min, this.minY, this.minZ, max, this.maxY, this.maxZ);
            case Y -> new Box(this.minX, min, this.minZ, this.maxX, max, this.maxZ);
            case Z -> new Box(this.minX, this.minY, min, this.maxX, this.maxY, max);
        };
    }

    /**
     * The part of this box which is not further than so many pixels from one of its sides
     */
    public Box slab(final Direction side, final float thickness) {
        final Axis axis = side.getAxis();

        if (side.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            return this.with(axis, this.max(axis) - thickness, this.max(axis));
        }

        return this.with(axis, this.min(axis), this.min(axis) + thickness);
    }

    public Box move(final float x, final float y, final float z) {
        return new Box(this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
    }

    public boolean contains(final double x, final double y, final double z) {
        return x >= this.minX && x <= this.maxX && y >= this.minY && y <= this.maxY && z >= this.minZ && z <= this.maxZ;
    }

    public double distanceToSqr(final double x, final double y, final double z) {
        final double dx = Math.max(0, Math.max(this.minX - x, x - this.maxX));
        final double dy = Math.max(0, Math.max(this.minY - y, y - this.maxY));
        final double dz = Math.max(0, Math.max(this.minZ - z, z - this.maxZ));
        return dx * dx + dy * dy + dz * dz;
    }

    public double volume() {
        return (double) this.size(Axis.X) * this.size(Axis.Y) * this.size(Axis.Z);
    }

    public VoxelShape shape() {
        return Block.box(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }
}
