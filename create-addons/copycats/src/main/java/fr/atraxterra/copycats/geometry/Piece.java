package fr.atraxterra.copycats.geometry;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import org.jspecify.annotations.Nullable;

/**
 * A piece of the block a copycat looks like: what is cut from it, and how far it is moved.
 *
 * @param source the box which is cut from the block
 * @param hidden the sides of the block which are not drawn, see {@link #mask}
 * @param slant  cuts the piece again, along a slanted plane
 */
public record Piece(Box source, float x, float y, float z, int hidden, @Nullable Slant slant) {

    public static int mask(final Direction... sides) {
        int mask = 0;

        for (final Direction side : sides) {
            mask |= 1 << side.get3DDataValue();
        }

        return mask;
    }

    public boolean isHidden(final Direction side) {
        return (this.hidden & 1 << side.get3DDataValue()) != 0;
    }

    public Box target() {
        return this.source.move(this.x, this.y, this.z);
    }

    public Piece turned(final Turn turn) {
        int hidden = 0;

        for (final Direction side : Direction.values()) {
            if (this.isHidden(side)) {
                hidden |= mask(turn.apply(side));
            }
        }

        return new Piece(
                turn.apply(this.source),
                turn.apply(Axis.X, this.x, this.y, this.z),
                turn.apply(Axis.Y, this.x, this.y, this.z),
                turn.apply(Axis.Z, this.x, this.y, this.z),
                hidden,
                this.slant == null ? null : this.slant.turned(turn));
    }
}
