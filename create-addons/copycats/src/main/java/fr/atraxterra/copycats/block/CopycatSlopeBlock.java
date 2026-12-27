package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Slant;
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
 * Rises from nothing to a whole block towards the side it faces
 */
public class CopycatSlopeBlock extends ShapedCopycatBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;

    public CopycatSlopeBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HALF, Half.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, HALF));
    }

    @Override
    protected Geometry shape(final BlockState state) {
        return slope(state, 0, 16);
    }

    static Geometry slope(final BlockState state, final int low, final int high) {
        final Slant slant = new Slant(Direction.UP, Direction.SOUTH, low, high);
        return Geometry.of(Part.of(0, slant.turned(Turn.facing(state.getValue(FACING), state.getValue(HALF) == Half.TOP))));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection()).setValue(HALF, half(context, point));
    }
}
