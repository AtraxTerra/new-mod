// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.content.basin_lid;

import com.jesz.createdieselgenerators.CDGRecipes;
import com.jesz.createdieselgenerators.recipe.CDGBasinRecipe;
import com.jesz.createdieselgenerators.recipe.CDGProcessingRecipe;
import com.jesz.createdieselgenerators.recipe.CDGRecipeParams;
import com.mojang.serialization.MapCodec;
import com.zurrtum.create.foundation.recipe.TimedRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class BasinFermentingRecipe extends CDGBasinRecipe implements TimedRecipe {
    public static final MapCodec<BasinFermentingRecipe> MAP_CODEC = CDGRecipeParams.mapCodec(BasinFermentingRecipe::new, CDGProcessingRecipe::params);
    public static final StreamCodec<RegistryFriendlyByteBuf, BasinFermentingRecipe> STREAM_CODEC = CDGRecipeParams.streamCodec(BasinFermentingRecipe::new, CDGProcessingRecipe::params);
    public static final RecipeSerializer<BasinFermentingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public BasinFermentingRecipe(CDGRecipeParams params) {
        super(params);
    }

    @Override
    public int time() {
        return getProcessingDuration();
    }

    @Override
    public RecipeSerializer<BasinFermentingRecipe> getSerializer() {
        return CDGRecipes.BASIN_FERMENTING.getSerializer();
    }

    @Override
    public RecipeType<BasinFermentingRecipe> getType() {
        return CDGRecipes.BASIN_FERMENTING.getType();
    }
}
