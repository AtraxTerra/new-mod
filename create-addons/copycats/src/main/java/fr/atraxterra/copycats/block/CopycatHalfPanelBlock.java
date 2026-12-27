package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Pieces;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Half of a panel of Create. Like this one, it rests on the side opposite to the one it faces. The offset tells which half it is
 */
public class CopycatHalfPanelBlock extends ShapedCopycatBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final EnumProperty<Direction> OFFSET = EnumProperty.create("offset", Direction.class);

    public CopycatHalfPanelBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.UP).setValue(OFFSET, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, OFFSET));
    }

    @Override
    protected Geometry shape(final BlockState state) {
        final Direction facing = state.getValue(FACING);
        Direction offset = state.getValue(OFFSET);

        if (offset.getAxis() == facing.getAxis()) {
            // only commands do that: there is no half of a panel in this direction
            offset = facing.getAxis().isVertical() ? Direction.NORTH : Direction.DOWN;
        }

        final Box box = Box.FULL.slab(facing.getOpposite(), 3).slab(offset, 8);
        return Geometry.of(new Part(0, Pieces.framed(box, facing), List.of(box)));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        final Direction facing = context.getNearestLookingDirection().getOpposite();
        // towards the nearest edge
        final Vec3 fromCenter = point.subtract(8, 8, 8);
        final Vec3 flat = fromCenter.subtract(facing.getUnitVec3().scale(fromCenter.dot(facing.getUnitVec3())));
        Direction offset = facing.getAxis().isVertical() ? context.getHorizontalDirection() : Direction.DOWN;
        double furthest = 0;

        for (final Direction side : Direction.values()) {
            if (side.getAxis() != facing.getAxis() && flat.dot(side.getUnitVec3()) > furthest) {
                furthest = flat.dot(side.getUnitVec3());
                offset = side;
            }
        }

        return this.defaultBlockState().setValue(FACING, facing).setValue(OFFSET, offset);
    }
}
