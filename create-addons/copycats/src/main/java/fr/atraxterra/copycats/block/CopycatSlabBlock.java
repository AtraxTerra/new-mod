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
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Halves of a block along any axis. The bottom is the half with the smaller coordinates
 */
public class CopycatSlabBlock extends MultiCopycatBlock {
    public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;
    public static final EnumProperty<SlabType> TYPE = BlockStateProperties.SLAB_TYPE;
    private static final List<String> SLOTS = List.of("bottom", "top");

    public CopycatSlabBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Axis.Y).setValue(TYPE, SlabType.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AXIS, TYPE));
    }

    @Override
    public List<String> slots() {
        return SLOTS;
    }

    @Override
    protected Geometry shape(final BlockState state) {
        final Axis axis = state.getValue(AXIS);
        final SlabType type = state.getValue(TYPE);
        return Geometry.of(
                type == SlabType.TOP ? null : Part.of(0, Box.FULL.slab(axis.getNegative(), 8)),
                type == SlabType.BOTTOM ? null : Part.of(1, Box.FULL.slab(axis.getPositive(), 8)));
    }

    private static SlabType half(final Axis axis, final Vec3 point) {
        return axis.choose(point.x, point.y, point.z) > 8 ? SlabType.TOP : SlabType.BOTTOM;
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        // upright when one looks straight ahead, like the panels of Create
        final Axis axis = context.getNearestLookingDirection().getAxis();
        return this.defaultBlockState().setValue(AXIS, axis).setValue(TYPE, half(axis, point));
    }

    @Override
    protected @Nullable BlockState grow(final BlockState state, final BlockPlaceContext context, final Vec3 point) {
        final SlabType type = state.getValue(TYPE);
        return type == SlabType.DOUBLE || half(state.getValue(AXIS), point) == type ? null : state.setValue(TYPE, SlabType.DOUBLE);
    }

    @Override
    protected BlockState remove(final BlockState state, final int slot) {
        // a slab always has a half: removing the last one is left to the caller
        return state.getValue(TYPE) == SlabType.DOUBLE ? state.setValue(TYPE, slot == 0 ? SlabType.TOP : SlabType.BOTTOM) : state;
    }

    @Override
    public @Nullable BlockState without(final BlockState state, final int slot) {
        return state.getValue(TYPE) == SlabType.DOUBLE ? this.remove(state, slot) : null;
    }
}
