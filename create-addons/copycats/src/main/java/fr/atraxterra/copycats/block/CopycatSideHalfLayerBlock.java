package fr.atraxterra.copycats.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;

/**
 * Layers on a wall: either one half above the other, or both side by side
 */
public class CopycatSideHalfLayerBlock extends HalfLayersBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final boolean stacked;

    public CopycatSideHalfLayerBlock(final Properties properties, final boolean stacked) {
        super(properties);
        this.stacked = stacked;
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    protected Direction base(final BlockState state) {
        return state.getValue(FACING);
    }

    @Override
    protected Direction negative(final BlockState state) {
        return this.stacked ? Direction.DOWN : state.getValue(FACING).getCounterClockWise();
    }

    @Override
    protected BlockState empty(final BlockPlaceContext context, final Vec3 point) {
        // on the wall which is clicked, or else on the side one looks at
        final Direction face = context.getClickedFace();
        return this.defaultBlockState().setValue(FACING, face.getAxis().isHorizontal() ? face.getOpposite() : context.getHorizontalDirection());
    }
}
