package com.minecolonies.api.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * Access to the recipes of a level and their static inputs and outputs.
 */
public final class RecipeUtils
{
    /**
     * Recipes the server sent to this client. Clients don't know any recipe unless the server is asked to sync its type.
     */
    private static volatile RecipeMap clientRecipes = RecipeMap.EMPTY;

    private RecipeUtils()
    {
    }

    /**
     * @param recipes the recipes received from the server.
     */
    public static void setClientRecipes(@NotNull final RecipeMap recipes)
    {
        clientRecipes = recipes;
    }

    /**
     * @return all recipes on server side, those of the synced types on client side.
     */
    @NotNull
    public static RecipeMap getRecipes(@NotNull final Level level)
    {
        return level instanceof final ServerLevel serverLevel ? serverLevel.recipeAccess().recipeMap() : clientRecipes;
    }

    /**
     * @return result of the recipe as shown in recipe viewers, empty if it depends on the inputs.
     */
    @NotNull
    public static ItemStack getResult(@NotNull final Recipe<?> recipe, @NotNull final HolderLookup.Provider registries)
    {
        final List<RecipeDisplay> displays = recipe.display();
        if (displays.isEmpty())
        {
            return ItemStack.EMPTY;
        }
        final ContextMap context =
            new ContextMap.Builder().withParameter(SlotDisplayContext.REGISTRIES, registries).create(SlotDisplayContext.CONTEXT);
        return displays.getFirst().result().resolveForFirstStack(context);
    }

    /**
     * @return the ingredients, without empty slots.
     */
    @NotNull
    public static List<Ingredient> getIngredients(@NotNull final Recipe<?> recipe)
    {
        return recipe instanceof final ShapedRecipe shaped
            ? shaped.getIngredients().stream().flatMap(Optional::stream).toList()
            : recipe.placementInfo().ingredients();
    }
}
