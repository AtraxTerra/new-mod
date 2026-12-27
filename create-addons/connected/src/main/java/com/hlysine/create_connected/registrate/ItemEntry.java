package com.hlysine.create_connected.registrate;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ItemEntry<T extends Item> extends ItemProviderEntry<Item, T> {
    public ItemEntry(ResourceKey<Item> key) {
        super(key);
    }
}
