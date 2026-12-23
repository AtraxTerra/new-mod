package dev.simulated_team.simulated.registrate.core;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEntry<T extends Block> extends ItemProviderEntry<Block, T> {

    public BlockEntry(final ResourceKey<Block> key) {
        super(key);
    }

    public BlockState getDefaultState() {
        return this.get().defaultBlockState();
    }

    public boolean has(final BlockState state) {
        return state.is(this.get());
    }
}
