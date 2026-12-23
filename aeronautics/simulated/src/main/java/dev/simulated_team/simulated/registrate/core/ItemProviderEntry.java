package dev.simulated_team.simulated.registrate.core;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ItemProviderEntry<R extends ItemLike, T extends R> extends RegistryEntry<R, T> implements ItemLike {

    public ItemProviderEntry(final ResourceKey<R> key) {
        super(key);
    }

    @Override
    public Item asItem() {
        return this.get().asItem();
    }

    public ItemStack asStack() {
        return new ItemStack(this);
    }

    public ItemStack asStack(final int count) {
        return new ItemStack(this, count);
    }

    public boolean isIn(final ItemStack stack) {
        return stack.is(this.asItem());
    }
}
