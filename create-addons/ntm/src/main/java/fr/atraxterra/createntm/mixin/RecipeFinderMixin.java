package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.zurrtum.create.foundation.recipe.RecipeFinder;
import fr.atraxterra.createntm.recipe.PlainRecipes;
import java.util.Collection;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The recipes among which the mixer and the press look for theirs. */
@Mixin(RecipeFinder.class)
public abstract class RecipeFinderMixin {
    @ModifyExpressionValue(method = "startSearch", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipes()Ljava/util/Collection;"))
    private static Collection<RecipeHolder<?>> createntm$recipesOfNtm(Collection<RecipeHolder<?>> recipes) {
        return PlainRecipes.readable(recipes);
    }
}
