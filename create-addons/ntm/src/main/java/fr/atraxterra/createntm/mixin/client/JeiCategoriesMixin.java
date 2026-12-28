package fr.atraxterra.createntm.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fr.atraxterra.createntm.recipe.PlainRecipes;
import java.util.Collection;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** What JEI shows for the mixer and the press. These classes are only there with JEI. */
@Mixin(targets = {
    "com.zurrtum.create.client.compat.jei.category.AutoMixingCategory",
    "com.zurrtum.create.client.compat.jei.category.AutoCompactingCategory"
})
public abstract class JeiCategoriesMixin {
    @ModifyExpressionValue(method = "getRecipes", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/crafting/RecipeMap;byType(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/Collection;"))
    private static Collection<RecipeHolder<CraftingRecipe>> createntm$recipesOfNtm(Collection<RecipeHolder<CraftingRecipe>> recipes) {
        return PlainRecipes.readable(recipes);
    }
}
