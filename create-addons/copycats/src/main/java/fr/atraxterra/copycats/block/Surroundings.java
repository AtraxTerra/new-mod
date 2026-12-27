package fr.atraxterra.copycats.block;

import com.zurrtum.create.content.decoration.copycat.CopycatBlock;
import com.zurrtum.create.content.decoration.copycat.CopycatBlockEntity;
import fr.atraxterra.copycats.entity.CopycatMaterials;
import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Mask;
import fr.atraxterra.copycats.geometry.Part;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The blocks around a copycat, seen as parts: the ones of the copycats, and a single one for a full block.
 * Tells which parts touch each other, to hide the sides in between and to connect their textures.
 */
public final class Surroundings {
    private static final Map<Box, Part> BOXES = new ConcurrentHashMap<>();

    private final BlockGetter level;
    private final Map<BlockPos, List<Place>> known = new HashMap<>();

    public Surroundings(final BlockGetter level) {
        this.level = level;
    }

    /**
     * @param state the block at the position, which might not be in the level yet
     */
    public Surroundings(final BlockGetter level, final BlockPos pos, final BlockState state) {
        this(level);
        this.known.put(pos.immutable(), this.look(pos, state));
    }

    /**
     * A part somewhere in the level.
     *
     * @param material the block it looks like
     * @param connects whether its textures connect to the ones around
     */
    public record Place(BlockPos pos, Part part, BlockState material, boolean connects) {
    }

    public List<Place> at(final BlockPos pos) {
        final List<Place> known = this.known.get(pos);

        if (known != null) {
            return known;
        }

        final List<Place> places = this.look(pos, this.level.getBlockState(pos));
        this.known.put(pos.immutable(), places);
        return places;
    }

    private List<Place> look(final BlockPos pos, final BlockState state) {
        final BlockPos at = pos.immutable();

        if (state.getBlock() instanceof final Copycat copycat) {
            final CopycatMaterials materials = this.level.getBlockEntity(pos) instanceof final CopycatMaterials found && found.fits(copycat) ? found : null;
            return copycat.geometry(state).parts().stream().map(part -> materials == null
                    ? new Place(at, part, CopycatMaterials.none(), true)
                    : new Place(at, part, materials.material(part.slot()), materials.connects(part.slot()))).toList();
        }

        if (state.getBlock() instanceof CopycatBlock) {
            // the ones of Create itself are a single box
            final AABB bounds = state.getShape(this.level, pos).bounds();
            final Box box = new Box((float) bounds.minX * 16, (float) bounds.minY * 16, (float) bounds.minZ * 16, (float) bounds.maxX * 16, (float) bounds.maxY * 16, (float) bounds.maxZ * 16);
            final BlockState material = this.level.getBlockEntity(pos) instanceof final CopycatBlockEntity found ? found.getMaterial() : CopycatMaterials.none();
            return List.of(new Place(at, BOXES.computeIfAbsent(box, key -> Part.of(0, key)), material, true));
        }

        if (!state.isAir() && Block.isShapeFullBlock(state.getShape(this.level, pos))) {
            return List.of(new Place(at, Part.FULL, state, true));
        }

        return List.of();
    }

    /**
     * Whether nothing can be seen of a side of a part, because of what is in front of it
     */
    public boolean isHidden(final Place place, final Direction side) {
        final Direction opposite = side.getOpposite();
        final float edge = place.part().edge(side);
        final boolean atBorder = edge == Part.border(side);
        final float otherEdge = atBorder ? Part.border(opposite) : edge;
        final Mask outline = place.part().outline(side);
        Mask covered = Mask.EMPTY;

        for (final Place other : this.at(atBorder ? place.pos().relative(side) : place.pos())) {
            if (other == place || other.part().edge(opposite) != otherEdge || !hides(other.material(), place.material(), side)) {
                continue;
            }

            final Mask touching = other.part().outline(opposite);
            // a slanted part does not entirely cover all of what it touches, but it hides another one of the same shape
            covered = covered.or(atBorder && !touching.equals(outline) ? other.part().cover(opposite) : touching);
        }

        return covered.covers(outline);
    }

    /**
     * Whether nothing of a block can be seen through another one. The material of an empty copycat counts as solid for the game,
     * but its texture has holes: one can always look through it
     */
    private static boolean hides(final BlockState front, final BlockState behind, final Direction side) {
        return front.isSolidRender() && !CopycatMaterials.isNone(front) || behind.skipRendering(front, side);
    }

    /**
     * Whether a copycat covers the whole side of the block next to it
     *
     * @param side where the other block is
     */
    public static boolean hides(final BlockGetter level, final BlockPos pos, final BlockState state, final BlockState neighbour, final Direction side) {
        if (!(level.getBlockEntity(pos) instanceof CopycatMaterials)) {
            // asked without a level: there is no telling
            return false;
        }

        Mask covered = Mask.EMPTY;

        for (final Place place : new Surroundings(level, pos, state).at(pos)) {
            if (hides(place.material(), neighbour, side.getOpposite())) {
                covered = covered.or(place.part().cover(side));
            }
        }

        return covered.covers(Mask.FULL);
    }

    /**
     * The part which goes on with this one beyond one of its sides, as if both were whole blocks next to each other
     */
    public @Nullable Place beyond(final Place place, final Direction side) {
        final Direction opposite = side.getOpposite();
        final float edge = place.part().edge(side);
        final boolean atBorder = edge == Part.border(side);
        final float otherEdge = atBorder ? Part.border(opposite) : edge;
        final List<Place> others = this.at(atBorder ? place.pos().relative(side) : place.pos());
        final Mask outline = place.part().outline(side);

        for (final Place other : others) {
            if (other != place && other.connects() && other.part().edge(opposite) == otherEdge && !outline.isEmpty() && other.part().outline(opposite).equals(outline)) {
                return other;
            }
        }

        if (!atBorder) {
            return null;
        }

        // the parts of a block which look the same count as one
        final Mask touching = touching(others, place.material(), opposite);

        if (touching.isEmpty() || !touching.equals(touching(this.at(place.pos()), place.material(), side))) {
            return null;
        }

        for (final Place other : others) {
            if (other.connects() && other.material().is(place.material().getBlock()) && !other.part().outline(opposite).isEmpty() && other.part().edge(opposite) == otherEdge) {
                return other;
            }
        }

        return null;
    }

    private static Mask touching(final List<Place> places, final BlockState material, final Direction side) {
        Mask mask = Mask.EMPTY;

        for (final Place place : places) {
            if (place.connects() && place.material().is(material.getBlock()) && place.part().edge(side) == Part.border(side)) {
                mask = mask.or(place.part().outline(side));
            }
        }

        return mask;
    }

    /**
     * Goes from part to part, one step along each axis at most
     */
    public @Nullable Place reach(final Place from, final int x, final int y, final int z) {
        if (x == 0 && y == 0 && z == 0) {
            return from;
        }

        if (x != 0) {
            final Place next = this.beyond(from, x > 0 ? Direction.EAST : Direction.WEST);
            final Place end = next == null ? null : this.reach(next, 0, y, z);

            if (end != null) {
                return end;
            }
        }

        if (y != 0) {
            final Place next = this.beyond(from, y > 0 ? Direction.UP : Direction.DOWN);
            final Place end = next == null ? null : this.reach(next, x, 0, z);

            if (end != null) {
                return end;
            }
        }

        if (z != 0) {
            final Place next = this.beyond(from, z > 0 ? Direction.SOUTH : Direction.NORTH);
            return next == null ? null : this.reach(next, x, y, 0);
        }

        return null;
    }

    /**
     * What another block should see instead of a copycat, to connect its textures or not
     *
     * @param queryPos where the other block is
     */
    public static BlockState appearance(final BlockState state, final BlockGetter level, final BlockPos pos, final @Nullable BlockPos queryPos) {
        final BlockState main = CopycatMaterials.main(level, pos);

        if (main.isAir()) {
            return state;
        }

        if (queryPos == null || queryPos.equals(pos)) {
            return main;
        }

        final Vec3i way = pos.subtract(queryPos);

        if (Math.abs(way.getX()) <= 1 && Math.abs(way.getY()) <= 1 && Math.abs(way.getZ()) <= 1) {
            final Surroundings around = new Surroundings(level, pos, state);

            if (around.at(queryPos).isEmpty()) {
                // not a full block. Seen from there, a side is there or not, as a whole
                around.known.put(queryPos.immutable(), List.of(new Place(queryPos.immutable(), Part.FULL, main, true)));
            }

            for (final Place place : around.at(queryPos)) {
                final Place end = around.reach(place, way.getX(), way.getY(), way.getZ());

                if (end != null && end.pos().equals(pos)) {
                    return end.material();
                }
            }
        }

        return state;
    }
}
