package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Two halves of a side of the block, each with its own number of layers and its own material
 */
public abstract class HalfLayersBlock extends MultiCopycatBlock {
    public static final IntegerProperty NEGATIVE = IntegerProperty.create("negative_layers", 0, 8);
    public static final IntegerProperty POSITIVE = IntegerProperty.create("positive_layers", 0, 8);
    private static final List<IntegerProperty> LAYERS = List.of(NEGATIVE, POSITIVE);
    private static final List<String> SLOTS = List.of(NEGATIVE.getName(), POSITIVE.getName());

    protected HalfLayersBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(NEGATIVE, 1).setValue(POSITIVE, 0));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(NEGATIVE, POSITIVE));
    }

    /**
     * @return the side the layers rest on
     */
    protected abstract Direction base(BlockState state);

    /**
     * @return where the half with the negative layers is
     */
    protected abstract Direction negative(BlockState state);

    /**
     * The state without layers, for a place where there is none yet
     */
    protected abstract BlockState empty(BlockPlaceContext context, Vec3 point);

    @Override
    public List<String> slots() {
        return SLOTS;
    }

    @Override
    protected Geometry shape(final BlockState state) {
        return Geometry.of(this.part(state, 0), this.part(state, 1));
    }

    private @Nullable Part part(final BlockState state, final int slot) {
        final int layers = state.getValue(LAYERS.get(slot));
        final Direction negative = this.negative(state);
        return layers == 0 ? null : Part.of(slot, Box.FULL.slab(slot == 0 ? negative : negative.getOpposite(), 8).slab(this.base(state), 2 * layers));
    }

    private IntegerProperty half(final BlockState state, final Vec3 point) {
        final Direction negative = this.negative(state);
        final boolean positiveSide = negative.getAxis().choose(point.x, point.y, point.z) > 8;
        return positiveSide == (negative.getAxisDirection() == Direction.AxisDirection.POSITIVE) ? NEGATIVE : POSITIVE;
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        final BlockState empty = this.empty(context, point).setValue(NEGATIVE, 0).setValue(POSITIVE, 0);
        return empty.setValue(this.half(empty, point), 1);
    }

    @Override
    protected @Nullable BlockState grow(final BlockState state, final BlockPlaceContext context, final Vec3 point) {
        final IntegerProperty half = this.half(state, point);
        return state.getValue(half) == 8 || this.isFilled(state, point) ? null : state.cycle(half);
    }

    @Override
    protected BlockState remove(final BlockState state, final int slot) {
        return state.setValue(LAYERS.get(slot), 0);
    }

    @Override
    public int itemCount(final BlockState state, final int slot) {
        return state.getValue(LAYERS.get(slot));
    }
}
