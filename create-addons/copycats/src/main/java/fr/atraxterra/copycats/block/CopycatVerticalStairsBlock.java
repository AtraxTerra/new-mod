package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Pieces;
import fr.atraxterra.copycats.geometry.Turn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Stairs lying on their side: a thick slab on the side it faces, and a beam next to it.
 * Where they are placed between horizontal and upright stairs, they become the corner between both, and stay so
 */
public class CopycatVerticalStairsBlock extends ShapedCopycatBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Side> SIDE = EnumProperty.create("side", Side.class);
    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("vertical_stair_shape", Shape.class);

    /**
     * Where the beam is, as someone sees it who looks at the slab from the inside of the block
     */
    public enum Side implements StringRepresentable {
        LEFT, RIGHT;

        @Override
        public String getSerializedName() {
            return this == LEFT ? "left" : "right";
        }
    }

    /**
     * An outer corner only has the upper or the lower half of the beam, an inner one also has this half on the other side
     */
    public enum Shape implements StringRepresentable {
        STRAIGHT("straight", StairsShape.STRAIGHT),
        OUTER_TOP("outer_top", StairsShape.OUTER_RIGHT),
        OUTER_BOTTOM("outer_bottom", StairsShape.OUTER_LEFT),
        INNER_TOP("inner_top", StairsShape.INNER_RIGHT),
        INNER_BOTTOM("inner_bottom", StairsShape.INNER_LEFT);

        private final String name;
        /**
         * The same shape for stairs whose slab is at the bottom and whose left is at the bottom here
         */
        private final StairsShape lying;

        Shape(final String name, final StairsShape lying) {
            this.name = name;
            this.lying = lying;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public CopycatVerticalStairsBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SIDE, Side.LEFT).setValue(SHAPE, Shape.STRAIGHT));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, SIDE, SHAPE));
    }

    private static Direction beam(final BlockState state) {
        final Direction facing = state.getValue(FACING);
        return state.getValue(SIDE) == Side.LEFT ? facing.getCounterClockWise() : facing.getClockWise();
    }

    @Override
    protected Geometry shape(final BlockState state) {
        final StairsShape lying = state.getValue(SHAPE).lying;
        // from stairs which rise to the south: the bottom goes to the slab, the south to the beam and the east to the bottom
        final Turn turn = new Turn(Direction.DOWN, state.getValue(FACING).getOpposite(), beam(state));
        return Geometry.of(new Part(0, Pieces.stairs(lying), stairs(lying)).turned(turn));
    }

    /**
     * The boxes of stairs which rise to the south
     */
    public static List<Box> stairs(final StairsShape shape) {
        final Box slab = new Box(0, 0, 0, 16, 8, 16), back = new Box(0, 8, 8, 16, 16, 16);
        return switch (shape) {
            case STRAIGHT -> List.of(slab, back);
            case INNER_LEFT -> List.of(slab, back, new Box(8, 8, 0, 16, 16, 8));
            case INNER_RIGHT -> List.of(slab, back, new Box(0, 8, 0, 8, 16, 8));
            case OUTER_LEFT -> List.of(slab, new Box(8, 8, 8, 16, 16, 16));
            case OUTER_RIGHT -> List.of(slab, new Box(0, 8, 8, 8, 16, 16));
        };
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        final Direction facing = context.getHorizontalDirection();
        final Direction left = facing.getCounterClockWise();
        final boolean leftSide = left.getAxis().choose(point.x, point.y, point.z) > 8 == (left.getAxisDirection() == Direction.AxisDirection.POSITIVE);
        final BlockState straight = this.defaultBlockState().setValue(FACING, facing).setValue(SIDE, leftSide ? Side.LEFT : Side.RIGHT);
        return straight.setValue(SHAPE, shape(context.getLevel(), context.getClickedPos(), straight));
    }

    private static Shape shape(final BlockGetter level, final BlockPos pos, final BlockState state) {
        final Direction beam = beam(state);
        final Half gap = lying(level.getBlockState(pos.relative(beam.getOpposite())), state);

        if (gap != null) {
            return gap == Half.TOP ? Shape.INNER_TOP : Shape.INNER_BOTTOM;
        }

        final Half behind = lying(level.getBlockState(pos.relative(beam)), state);

        // the beam has to come from the other side of the corner
        if (behind == Half.BOTTOM && goesOn(level.getBlockState(pos.below()), state) && !goesOn(level.getBlockState(pos.above()), state)) {
            return Shape.OUTER_BOTTOM;
        }

        if (behind == Half.TOP && goesOn(level.getBlockState(pos.above()), state) && !goesOn(level.getBlockState(pos.below()), state)) {
            return Shape.OUTER_TOP;
        }

        return Shape.STRAIGHT;
    }

    /**
     * @return the half of horizontal stairs with the same back, null if there are none
     */
    private static @Nullable Half lying(final BlockState neighbour, final BlockState state) {
        return StairBlock.isStairs(neighbour) && neighbour.getValue(StairBlock.FACING) == state.getValue(FACING) ? neighbour.getValue(StairBlock.HALF) : null;
    }

    private static boolean goesOn(final BlockState neighbour, final BlockState state) {
        return neighbour.is(state.getBlock()) && neighbour.getValue(FACING) == state.getValue(FACING) && neighbour.getValue(SIDE) == state.getValue(SIDE);
    }
}
