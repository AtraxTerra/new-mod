package fr.atraxterra.createntm.recipe;

import com.hbm.inventory.recipes.crafting.StateShapelessRecipe;
import com.hbm.inventory.recipes.ingredient.HbmRecipeIngredient;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * The shapeless recipes of NTM are of a kind of their own, and the machines of Create which craft without a grid only know the kind of
 * Minecraft. They are given one of that kind for each: the mixed powders, the cement, the fertilizer, the nuclear fuels.
 *
 * <p>The recipes which empty a canister, keep a tool or pass the state of an item to the result stay on the crafting table.
 */
public final class PlainRecipes {
    private PlainRecipes() {
    }

    /** The same recipes, where those of NTM can be read by Create. */
    @SuppressWarnings("unchecked")
    public static <H extends RecipeHolder<?>> Collection<H> readable(Collection<H> recipes) {
        List<H> all = new ArrayList<>(recipes.size());
        for (H recipe : recipes) {
            all.add(recipe.value() instanceof StateShapelessRecipe ntm ? (H) plain(recipe, ntm) : recipe);
        }
        return all;
    }

    private static RecipeHolder<?> plain(RecipeHolder<?> holder, StateShapelessRecipe recipe) {
        List<Ingredient> ingredients = recipe.placementInfo().ingredients();
        if (recipe.resultCarrier() != null || ingredients.isEmpty()) {
            return holder;
        }
        for (Ingredient ingredient : ingredients) {
            if (!(ingredient.getCustomIngredient() instanceof HbmRecipeIngredient needed) || needed.remainder()
                || needed.base().getCustomIngredient() != null) {
                return holder;
            }
        }
        ItemStack result = recipe.assemble(CraftingInput.EMPTY);
        return result.isEmpty() ? holder : new RecipeHolder<>(holder.id(), new ShapelessRecipe(
            new Recipe.CommonInfo(recipe.showNotification()), new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group()),
            ItemStackTemplate.fromNonEmptyStack(result), ingredients
        ));
    }
}
