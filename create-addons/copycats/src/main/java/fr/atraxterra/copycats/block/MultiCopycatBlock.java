package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Part;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A copycat with a material for each of its parts
 */
public abstract class MultiCopycatBlock extends ShapedCopycatBlock {
    protected MultiCopycatBlock(final Properties properties) {
        super(properties);
    }

    @Override
    public abstract List<String> slots();

    /**
     * The state without a part, whatever remains
     */
    protected abstract BlockState remove(BlockState state, int slot);

    @Override
    public @Nullable BlockState without(final BlockState state, final int slot) {
        final BlockState rest = this.remove(state, slot);
        return this.geometry(rest).parts().isEmpty() ? null : rest;
    }

    @Override
    public int itemCount(final BlockState state, final int slot) {
        return 1;
    }

    @Override
    public int itemCount(final BlockState state) {
        return this.geometry(state).parts().stream().mapToInt(Part::slot).map(slot -> this.itemCount(state, slot)).sum();
    }
}
