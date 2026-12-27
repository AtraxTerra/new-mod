package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Up to eight cubes, half as large as a block. The number of a cube has a bit for the top, one for the south and one for the east
 */
public class CopycatByteBlock extends MultiCopycatBlock {
    private static final List<BooleanProperty> CUBES = IntStream.range(0, 8).mapToObj(i -> BooleanProperty.create(
            ((i & 4) == 0 ? "bottom_" : "top_") + ((i & 2) == 0 ? "north" : "south") + ((i & 1) == 0 ? "west" : "east"))).toList();
    private static final List<String> SLOTS = CUBES.stream().map(Property::getName).toList();

    public CopycatByteBlock(final Properties properties) {
        super(properties);
        BlockState state = this.defaultBlockState();

        for (final BooleanProperty cube : CUBES) {
            state = state.setValue(cube, cube == CUBES.getFirst());
        }

        this.registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(CUBES.toArray(BooleanProperty[]::new)));
    }

    @Override
    public List<String> slots() {
        return SLOTS;
    }

    @Override
    protected Geometry shape(final BlockState state) {
        return new Geometry(IntStream.range(0, 8).filter(i -> state.getValue(CUBES.get(i)))
                .mapToObj(i -> Part.of(i, new Box(0, 0, 0, 8, 8, 8).move((i & 1) == 0 ? 0 : 8, (i & 4) == 0 ? 0 : 8, (i & 2) == 0 ? 0 : 8))).toList());
    }

    private static BooleanProperty cube(final Vec3 point) {
        return CUBES.get((point.x > 8 ? 1 : 0) | (point.z > 8 ? 2 : 0) | (point.y > 8 ? 4 : 0));
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState().setValue(CUBES.getFirst(), false).setValue(cube(point), true);
    }

    @Override
    protected @Nullable BlockState grow(final BlockState state, final BlockPlaceContext context, final Vec3 point) {
        final BooleanProperty cube = cube(point);
        return state.getValue(cube) ? null : state.setValue(cube, true);
    }

    @Override
    protected BlockState remove(final BlockState state, final int slot) {
        return state.setValue(CUBES.get(slot), false);
    }
}
