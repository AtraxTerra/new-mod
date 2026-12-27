package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Pieces;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Up to four thin squares on one side of a block, as someone sees them who looks at this side from the inside.
 * The number of a square has a bit for the right and one for the bottom
 */
public class CopycatBytePanelBlock extends MultiCopycatBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    private static final List<BooleanProperty> SQUARES = IntStream.range(0, 4).mapToObj(i -> BooleanProperty.create(
            ((i & 2) == 0 ? "top_" : "bottom_") + ((i & 1) == 0 ? "left" : "right"))).toList();
    private static final List<String> SLOTS = SQUARES.stream().map(Property::getName).toList();

    public CopycatBytePanelBlock(final Properties properties) {
        super(properties);
        BlockState state = this.defaultBlockState().setValue(FACING, Direction.SOUTH);

        for (final BooleanProperty square : SQUARES) {
            state = state.setValue(square, square == SQUARES.getFirst());
        }

        this.registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING).add(SQUARES.toArray(BooleanProperty[]::new)));
    }

    @Override
    public List<String> slots() {
        return SLOTS;
    }

    private static Direction left(final Direction facing) {
        return facing.getAxis().isVertical() ? Direction.EAST : facing.getCounterClockWise();
    }

    private static Direction top(final Direction facing) {
        return facing.getAxis().isVertical() ? Direction.NORTH : Direction.UP;
    }

    private static Box square(final Direction facing, final int slot) {
        final Direction left = left(facing), top = top(facing);
        Box box = Box.FULL.slab(facing, 3);
        final Box column = box.slab((slot & 1) == 0 ? left : left.getOpposite(), 8);
        box = column.slab((slot & 2) == 0 ? top : top.getOpposite(), 8);
        return box;
    }

    @Override
    protected Geometry shape(final BlockState state) {
        final Direction facing = state.getValue(FACING);
        return new Geometry(IntStream.range(0, 4).filter(i -> state.getValue(SQUARES.get(i))).mapToObj(i -> {
            final Box box = square(facing, i);
            return new Part(i, Pieces.framed(box, facing.getOpposite()), List.of(box));
        }).toList());
    }

    private static boolean isTowards(final Direction side, final Vec3 point) {
        final Axis axis = side.getAxis();
        return axis.choose(point.x, point.y, point.z) > 8 == (side.getAxisDirection() == Direction.AxisDirection.POSITIVE);
    }

    private static BooleanProperty square(final Direction facing, final Vec3 point) {
        return SQUARES.get((isTowards(left(facing), point) ? 0 : 1) | (isTowards(top(facing), point) ? 0 : 2));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        // on the side one looks at
        final Direction facing = context.getNearestLookingDirection();
        return this.defaultBlockState().setValue(SQUARES.getFirst(), false).setValue(FACING, facing).setValue(square(facing, point), true);
    }

    @Override
    protected @Nullable BlockState grow(final BlockState state, final BlockPlaceContext context, final Vec3 point) {
        final Direction facing = state.getValue(FACING);
        final BooleanProperty square = square(facing, point);
        return state.getValue(square) || !isTowards(facing, point) ? null : state.setValue(square, true);
    }

    @Override
    protected BlockState remove(final BlockState state, final int slot) {
        return state.setValue(SQUARES.get(slot), false);
    }
}
