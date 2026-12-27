package fr.atraxterra.copycats.geometry;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;

/**
 * A slanted side of a block: seen from one side, the block is not flat but rises steadily towards another side.
 *
 * @param top  the side which is slanted
 * @param rise the side towards which it rises
 * @param low  its height where it is the lowest, in pixels from the side opposite to the slanted one
 * @param high its height where it is the highest
 */
public record Slant(Direction top, Direction rise, float low, float high) {
    /**
     * @param along how far one is on the way up, from 0 to 16
     */
    public float height(final float along) {
        return this.low + (this.high - this.low) * along / 16;
    }

    /**
     * How far something is from the side opposite to the given one, from where it is along the axis of the side, and the other way round
     */
    public static float towards(final Direction side, final float coordinate) {
        return side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? coordinate : 16 - coordinate;
    }

    /**
     * @return the axis along which the slanted side is always at the same height
     */
    public Axis sideways() {
        for (final Axis axis : Axis.VALUES) {
            if (axis != this.top.getAxis() && axis != this.rise.getAxis()) {
                return axis;
            }
        }

        throw new IllegalStateException(this.toString());
    }

    public Slant turned(final Turn turn) {
        return new Slant(turn.apply(this.top), turn.apply(this.rise), this.low, this.high);
    }
}
