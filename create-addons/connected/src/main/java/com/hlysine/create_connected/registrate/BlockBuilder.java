package com.hlysine.create_connected.registrate;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class BlockBuilder<T extends Block, P> extends Builder<Block, T, P, BlockBuilder<T, P>> {

    private final Function<BlockBehaviour.Properties, T> factory;
    private Supplier<BlockBehaviour.Properties> initial = BlockBehaviour.Properties::of;
    private UnaryOperator<BlockBehaviour.Properties> properties = UnaryOperator.identity();

    public BlockBuilder(Registrate owner, P parent, String name, Function<BlockBehaviour.Properties, T> factory) {
        super(owner, parent, name, Registries.BLOCK, BlockEntry::new);
        this.factory = factory;
    }

    public BlockBuilder<T, P> initialProperties(Supplier<? extends Block> block) {
        initial = () -> BlockBehaviour.Properties.ofFullCopy(block.get());
        return this;
    }

    public BlockBuilder<T, P> properties(UnaryOperator<BlockBehaviour.Properties> operator) {
        UnaryOperator<BlockBehaviour.Properties> previous = properties;
        properties = p -> operator.apply(previous.apply(p));
        return this;
    }

    public ItemBuilder<BlockItem, BlockBuilder<T, P>> item() {
        return item(BlockItem::new);
    }

    public <I extends Item> ItemBuilder<I, BlockBuilder<T, P>> item(BiFunction<? super T, Item.Properties, ? extends I> item) {
        return new ItemBuilder<I, BlockBuilder<T, P>>(owner, this, name, p -> item.apply(getEntry(), p))
                .properties(Item.Properties::useBlockDescriptionPrefix);
    }

    public BlockBuilder<T, P> simpleItem() {
        return item().build();
    }

    @Override
    protected T create() {
        return factory.apply(properties.apply(initial.get()).setId(entry().getKey()));
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntry<T> register() {
        return (BlockEntry<T>) super.register();
    }
}
