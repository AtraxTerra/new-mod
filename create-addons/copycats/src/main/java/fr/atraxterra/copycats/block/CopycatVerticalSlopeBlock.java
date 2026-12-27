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
import net.minecraft.world.phys.Vec3;

/**
 * Half of a block, cut from one upright edge to the other. The one of the south has its corner in the south east
 */
public class CopycatVerticalSlopeBlock extends ShapedCopycatBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public CopycatVerticalSlopeBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    protected Geometry shape(final BlockState state) {
        return Geometry.of(Part.of(0, new Slant(Direction.NORTH, Direction.EAST, 0, 16).turned(Turn.facing(state.getValue(FACING), false))));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(FACING, corner(point));
    }
}
