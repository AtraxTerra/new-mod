package dev.simulated_team.simulated.registrate.core;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ItemEntry<T extends Item> extends ItemProviderEntry<Item, T> {

    public ItemEntry(final ResourceKey<Item> key) {
        super(key);
    }
}
