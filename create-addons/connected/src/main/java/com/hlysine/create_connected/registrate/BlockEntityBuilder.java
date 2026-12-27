package com.hlysine.create_connected.registrate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Renderers and visuals are registered by the client classes, so that a dedicated server never sees their types.
 */
public class BlockEntityBuilder<T extends BlockEntity, P> extends Builder<BlockEntityType<?>, BlockEntityType<T>, P, BlockEntityBuilder<T, P>> {

    @FunctionalInterface
    public interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }

    private final BlockEntityFactory<T> factory;
    private final List<Supplier<? extends Block>> validBlocks = new ArrayList<>();

    public BlockEntityBuilder(Registrate owner, P parent, String name, BlockEntityFactory<T> factory) {
        super(owner, parent, name, Registries.BLOCK_ENTITY_TYPE, BlockEntityEntry::new);
        this.factory = factory;
    }

    public BlockEntityBuilder<T, P> validBlock(Supplier<? extends Block> block) {
        validBlocks.add(block);
        return this;
    }

    @SafeVarargs
    public final BlockEntityBuilder<T, P> validBlocks(Supplier<? extends Block>... blocks) {
        validBlocks.addAll(List.of(blocks));
        return this;
    }

    @Override
    protected BlockEntityType<T> create() {
        Set<Block> blocks = validBlocks.stream().map(Supplier::get).collect(Collectors.toSet());
        return new BlockEntityType<>((pos, state) -> factory.create(getEntry(), pos, state), blocks);
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityEntry<T> register() {
        return (BlockEntityEntry<T>) super.register();
    }
}
