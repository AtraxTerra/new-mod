package fr.atraxterra.copycats.geometry;

import com.zurrtum.create.content.decoration.copycat.CopycatBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * The shapes of the states of a block, each one made when it is first needed
 */
public final class Geometries {
    private final Map<BlockState, Geometry> made = new ConcurrentHashMap<>();
    private final Function<BlockState, Geometry> maker;

    public Geometries(final Function<BlockState, Geometry> maker) {
        this.maker = maker;
    }

    public Geometry of(final BlockState state) {
        final Geometry known = this.made.get(state);

        if (known != null) {
            return known;
        }

        final BlockState dry = dry(state);
        final Geometry made = this.made.computeIfAbsent(dry, this.maker);
        this.made.put(state, made);
        return made;
    }

    /**
     * The state without what does not change its shape
     */
    public static BlockState dry(final BlockState state) {
        return state.setValue(BlockStateProperties.WATERLOGGED, false).setValue(CopycatBlock.EMISSIVE, false);
    }
}
