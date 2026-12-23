package dev.simulated_team.simulated.registrate.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.function.Function;
import java.util.function.UnaryOperator;

public class ItemBuilder<T extends Item, P> extends Builder<Item, T, P, ItemBuilder<T, P>> {

    private final Function<Item.Properties, T> factory;
    private UnaryOperator<Item.Properties> properties = UnaryOperator.identity();

    public ItemBuilder(final Registrate owner, final P parent, final String name, final Function<Item.Properties, T> factory) {
        super(owner, parent, name, Registries.ITEM, ItemEntry::new);
        this.factory = factory;
    }

    public ItemBuilder<T, P> properties(final UnaryOperator<Item.Properties> operator) {
        final UnaryOperator<Item.Properties> previous = this.properties;
        this.properties = p -> operator.apply(previous.apply(p));
        return this;
    }

    @Override
    protected T create() {
        return this.factory.apply(this.properties.apply(new Item.Properties()).setId(this.entry().getKey()));
    }

    @Override
    @SuppressWarnings("unchecked")
    public ItemEntry<T> register() {
        return (ItemEntry<T>) super.register();
    }
}
