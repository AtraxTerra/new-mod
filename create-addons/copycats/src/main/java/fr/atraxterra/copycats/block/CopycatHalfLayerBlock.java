package fr.atraxterra.copycats.block;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;

/**
 * Layers on the floor or at the ceiling, on the two halves along an axis
 */
public class CopycatHalfLayerBlock extends HalfLayersBlock {
    public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;

    public CopycatHalfLayerBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Axis.X).setValue(HALF, Half.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AXIS, HALF));
    }

    @Override
    protected Direction base(final BlockState state) {
        return state.getValue(HALF) == Half.TOP ? Direction.UP : Direction.DOWN;
    }

    @Override
    protected Direction negative(final BlockState state) {
        return state.getValue(AXIS).getNegative();
    }

    @Override
    protected BlockState empty(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis()).setValue(HALF, half(context, point));
    }
}
