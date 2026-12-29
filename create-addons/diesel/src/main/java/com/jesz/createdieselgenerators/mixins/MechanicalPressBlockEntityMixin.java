// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.mixins;

import com.jesz.createdieselgenerators.CDGRecipes;
import com.zurrtum.create.content.kinetics.press.MechanicalPressBlockEntity;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MechanicalPressBlockEntity.class)
public class MechanicalPressBlockEntityMixin {
    @Inject(method = "matchStaticFilters", at = @At("RETURN"), remap = false, cancellable = true)
    public void matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe, CallbackInfoReturnable<Boolean> cir){
        if (cir.getReturnValue())
            return;
        RecipeType<?> type = recipe.value().getType();
        if (type == CDGRecipes.COMPRESSION_MOLDING.getType() || type == CDGRecipes.COMPACTING.getType())
            cir.setReturnValue(true);
    }
}
