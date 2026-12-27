package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Pieces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Thin boards on any of the sides of a block, all with the same material.
 *
 * <p>Based on the copycat board of Create: Connected by Lysine (AGPL-3.0)
 */
public class CopycatBoardBlock extends ShapedCopycatBlock {
    public static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;

    public CopycatBoardBlock(final Properties properties) {
        super(properties);
        BlockState state = this.defaultBlockState();

        for (final Direction side : Direction.values()) {
            state = state.setValue(SIDES.get(side), side == Direction.DOWN);
        }

        this.registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(SIDES.values().toArray(BooleanProperty[]::new)));
    }

    private static List<Direction> sides(final BlockState state) {
        return Arrays.stream(Direction.values()).filter(side -> state.getValue(SIDES.get(side))).toList();
    }

    @Override
    protected Geometry shape(final BlockState state) {
        final List<Direction> sides = sides(state);

        if (sides.isEmpty()) {
            return Geometry.of();
        }

        return Geometry.of(new Part(0,
                Pieces.boards(Arrays.stream(Direction.values()).collect(Collectors.toMap(Function.identity(), sides::contains))),
                sides.stream().map(side -> Box.FULL.slab(side, 1)).toList()));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        final Direction side = context.getClickedFace().getOpposite();
        return this.defaultBlockState().setValue(SIDES.get(Direction.DOWN), false).setValue(SIDES.get(side), true);
    }

    /**
     * Adds a board to the side which is clicked from the inside of the block, or to the one across a board which is clicked
     */
    @Override
    protected @Nullable BlockState grow(final BlockState state, final BlockPlaceContext context, final Vec3 point) {
        final Direction face = context.getClickedFace(), back = face.getOpposite();
        final double depth = back.getAxis().choose(point.x, point.y, point.z);

        if (Math.abs(Part.border(back) - depth) > 2) {
            return null;
        }

        for (final Direction side : new Direction[]{back, face}) {
            if (!state.getValue(SIDES.get(side))) {
                return state.setValue(SIDES.get(side), true);
            }
        }

        return null;
    }

    @Override
    public int itemCount(final BlockState state) {
        return sides(state).size();
    }

    /**
     * The side of the board someone clicks. Where two of them meet, it is the one which faces the player
     */
    private static Direction side(final BlockState state, final UseOnContext context) {
        final BlockPos pos = context.getClickedPos();
        final Vec3 point = context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ()).scale(16);
        Direction best = sides(state).getFirst();
        double nearest = Double.MAX_VALUE;

        for (final Direction side : sides(state)) {
            final double depth = Math.abs(Part.border(side) - side.getAxis().choose(point.x, point.y, point.z));
            final double distance = side.getAxis() == context.getClickedFace().getAxis() ? depth - 1 : depth;

            if (distance < nearest) {
                nearest = distance;
                best = side;
            }
        }

        return best;
    }

    @Override
    public InteractionResult onSneakWrenched(final BlockState state, final UseOnContext context) {
        return sides(state).size() > 1 ? CopycatLogic.removeItem(this, state.setValue(SIDES.get(side(state, context)), false), context) : super.onSneakWrenched(state, context);
    }
}
