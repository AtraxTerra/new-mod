package dev.simulated_team.simulated.registrate.core;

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

    public BlockBuilder(final Registrate owner, final P parent, final String name, final Function<BlockBehaviour.Properties, T> factory) {
        super(owner, parent, name, Registries.BLOCK, BlockEntry::new);
        this.factory = factory;
    }

    public BlockBuilder<T, P> initialProperties(final Supplier<? extends Block> block) {
        this.initial = () -> BlockBehaviour.Properties.ofFullCopy(block.get());
        return this;
    }

    public BlockBuilder<T, P> properties(final UnaryOperator<BlockBehaviour.Properties> operator) {
        final UnaryOperator<BlockBehaviour.Properties> previous = this.properties;
        this.properties = p -> operator.apply(previous.apply(p));
        return this;
    }

    public ItemBuilder<BlockItem, BlockBuilder<T, P>> item() {
        return this.item(BlockItem::new);
    }

    public <I extends Item> ItemBuilder<I, BlockBuilder<T, P>> item(final BiFunction<? super T, Item.Properties, ? extends I> item) {
        return new ItemBuilder<I, BlockBuilder<T, P>>(this.owner, this, this.name, p -> item.apply(this.getEntry(), p)).properties(Item.Properties::useBlockDescriptionPrefix);
    }

    public BlockBuilder<T, P> simpleItem() {
        return this.item().build();
    }

    @Override
    protected T create() {
        return this.factory.apply(this.properties.apply(this.initial.get()).setId(this.entry().getKey()));
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntry<T> register() {
        return (BlockEntry<T>) super.register();
    }
}
