package dev.simulated_team.simulated.registrate.core;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

/**
 * A block for every colour of dye
 */
public class DyedBlockList<T extends Block> implements Iterable<BlockEntry<T>> {

    private final Map<DyeColor, BlockEntry<T>> blocks = new EnumMap<>(DyeColor.class);

    public DyedBlockList(final Function<DyeColor, BlockEntry<T>> factory) {
        for (final DyeColor color : DyeColor.values()) {
            this.blocks.put(color, factory.apply(color));
        }
    }

    public BlockEntry<T> get(final DyeColor color) {
        return this.blocks.get(color);
    }

    public boolean contains(final Block block) {
        return this.blocks.values().stream().anyMatch(entry -> entry.is(block));
    }

    @SuppressWarnings("unchecked")
    public BlockEntry<T>[] toArray() {
        return this.blocks.values().toArray(BlockEntry[]::new);
    }

    @Override
    public Iterator<BlockEntry<T>> iterator() {
        return this.blocks.values().iterator();
    }
}
