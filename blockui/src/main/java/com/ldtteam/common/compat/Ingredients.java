package com.ldtteam.common.compat;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * Enumeration of stacks which match an ingredient.
 */
public final class Ingredients
{
    private Ingredients()
    {
    }

    public static ItemStack[] items(final Ingredient ingredient)
    {
        return ingredient.getCustomIngredient() instanceof final StackListing listing
            ? listing.stacks().toArray(ItemStack[]::new)
            : ingredient.items().map(ItemStack::new).toArray(ItemStack[]::new);
    }

    /**
     * @return stacks with count of the ingredient
     */
    public static ItemStack[] items(final SizedIngredient ingredient)
    {
        return ingredient.ingredient().items().map(item -> new ItemStack(item, ingredient.count())).toArray(ItemStack[]::new);
    }
}
