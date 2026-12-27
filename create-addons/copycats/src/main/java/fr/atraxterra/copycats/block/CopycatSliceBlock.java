package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Turn;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;

/**
 * Grows out of an edge of the block, or out of a corner
 */
public class CopycatSliceBlock extends LayeredCopycatBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;

    private final boolean corner;

    /**
     * @param corner whether it is a cube in a corner. The one of the south is in the south east
     */
    public CopycatSliceBlock(final Properties properties, final boolean corner) {
        super(properties);
        this.corner = corner;
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HALF, Half.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, HALF));
    }

    @Override
    protected Geometry shape(final BlockState state) {
        final int size = 2 * state.getValue(LAYERS);
        final Box slice = new Box(this.corner ? 16 - size : 0, 0, 16 - size, 16, size, 16);
        return Geometry.of(Part.of(0, Turn.facing(state.getValue(FACING), state.getValue(HALF) == Half.TOP).apply(slice)));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(FACING, this.corner ? corner(point) : context.getHorizontalDirection()).setValue(HALF, half(context, point));
    }
}
