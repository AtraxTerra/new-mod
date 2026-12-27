package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;

/**
 * A beam through the middle of the block, half as thick
 */
public class CopycatBeamBlock extends PoleCopycatBlock {
    public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;

    public CopycatBeamBlock(final Properties properties) {
        super(properties, AXIS, state -> state.getValue(AXIS));
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Axis.Y));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AXIS));
    }

    @Override
    protected Geometry shape(final BlockState state) {
        return Geometry.of(Part.of(0, new Box(4, 4, 4, 12, 12, 12).with(state.getValue(AXIS), 0, 16)));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(AXIS, context.getNearestLookingDirection().getAxis());
    }
}
