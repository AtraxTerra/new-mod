package fr.atraxterra.copycats.block;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A copycat with a single material which grows by an eighth of a block with each item
 */
public abstract class LayeredCopycatBlock extends ShapedCopycatBlock {
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;

    protected LayeredCopycatBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LAYERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(LAYERS));
    }

    @Override
    protected @Nullable BlockState grow(final BlockState state, final BlockPlaceContext context, final Vec3 point) {
        return state.getValue(LAYERS) == 8 || this.isFilled(state, point) ? null : state.cycle(LAYERS);
    }

    @Override
    public int itemCount(final BlockState state) {
        return state.getValue(LAYERS);
    }
}
