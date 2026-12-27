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
import net.minecraft.world.phys.Vec3;

/**
 * Grows out of an upright edge of the block. The one of the south is in the south east
 */
public class CopycatVerticalSliceBlock extends LayeredCopycatBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public CopycatVerticalSliceBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    /**
     * An upright beam in a corner of the block
     */
    static Box upright(final Direction corner, final int size) {
        return Turn.facing(corner, false).apply(new Box(16 - size, 0, 16 - size, 16, 16, 16));
    }

    @Override
    protected Geometry shape(final BlockState state) {
        return Geometry.of(Part.of(0, upright(state.getValue(FACING), 2 * state.getValue(LAYERS))));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(FACING, corner(point));
    }
}
