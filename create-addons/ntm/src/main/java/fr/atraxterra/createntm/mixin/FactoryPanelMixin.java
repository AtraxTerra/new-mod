package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.zurrtum.create.content.logistics.factoryBoard.ServerFactoryPanelBehaviour;
import fr.atraxterra.createntm.recipe.PlainRecipes;
import java.util.Collection;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The recipes among which a factory gauge finds how to craft what it orders. */
@Mixin(ServerFactoryPanelBehaviour.class)
public abstract class FactoryPanelMixin {
    @ModifyExpressionValue(method = "searchForCraftingRecipe", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/crafting/RecipeMap;byType(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/Collection;"))
    private Collection<RecipeHolder<CraftingRecipe>> createntm$recipesOfNtm(Collection<RecipeHolder<CraftingRecipe>> recipes) {
        return PlainRecipes.readable(recipes);
    }
}
