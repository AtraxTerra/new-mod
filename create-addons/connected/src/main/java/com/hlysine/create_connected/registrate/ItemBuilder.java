package com.hlysine.create_connected.registrate;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

import java.util.function.Function;
import java.util.function.UnaryOperator;

public class ItemBuilder<T extends Item, P> extends Builder<Item, T, P, ItemBuilder<T, P>> {

    private final Function<Item.Properties, T> factory;
    private UnaryOperator<Item.Properties> properties = UnaryOperator.identity();

    public ItemBuilder(Registrate owner, P parent, String name, Function<Item.Properties, T> factory) {
        super(owner, parent, name, Registries.ITEM, ItemEntry::new);
        this.factory = factory;
    }

    public ItemBuilder<T, P> properties(UnaryOperator<Item.Properties> operator) {
        UnaryOperator<Item.Properties> previous = properties;
        properties = p -> operator.apply(previous.apply(p));
        return this;
    }

    @Override
    protected T create() {
        // the id comes first: some properties read it to build their default components
        return factory.apply(properties.apply(new Item.Properties().setId(entry().getKey())));
    }

    @Override
    @SuppressWarnings("unchecked")
    public ItemEntry<T> register() {
        return (ItemEntry<T>) super.register();
    }
}
