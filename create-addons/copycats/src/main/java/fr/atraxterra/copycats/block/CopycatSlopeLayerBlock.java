package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Geometry;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;

/**
 * A slope which becomes steeper with the first four layers and is raised by the others
 */
public class CopycatSlopeLayerBlock extends LayeredCopycatBlock {

    public CopycatSlopeLayerBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(CopycatSlopeBlock.FACING, Direction.NORTH).setValue(CopycatSlopeBlock.HALF, Half.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(CopycatSlopeBlock.FACING, CopycatSlopeBlock.HALF));
    }

    @Override
    protected Geometry shape(final BlockState state) {
        final int layers = state.getValue(LAYERS);
        return layers <= 4 ? CopycatSlopeBlock.slope(state, 0, 4 * layers) : CopycatSlopeBlock.slope(state, 4 * (layers - 4), 16);
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(CopycatSlopeBlock.FACING, context.getHorizontalDirection()).setValue(CopycatSlopeBlock.HALF, half(context, point));
    }
}
