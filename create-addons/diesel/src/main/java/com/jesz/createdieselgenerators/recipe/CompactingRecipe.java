package com.jesz.createdieselgenerators.recipe;

import com.jesz.createdieselgenerators.CDGRecipes;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/** Compacting under a mechanical press, as in Create, but which may give fluids: that of Create Fly only gives items. */
public class CompactingRecipe extends CDGBasinRecipe {
    public static final MapCodec<CompactingRecipe> MAP_CODEC = CDGRecipeParams.mapCodec(CompactingRecipe::new, CDGProcessingRecipe::params);
    public static final StreamCodec<RegistryFriendlyByteBuf, CompactingRecipe> STREAM_CODEC = CDGRecipeParams.streamCodec(CompactingRecipe::new, CDGProcessingRecipe::params);
    public static final RecipeSerializer<CompactingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public CompactingRecipe(CDGRecipeParams params) {
        super(params);
    }

    @Override
    public RecipeSerializer<CompactingRecipe> getSerializer() {
        return CDGRecipes.COMPACTING.getSerializer();
    }

    @Override
    public RecipeType<CompactingRecipe> getType() {
        return CDGRecipes.COMPACTING.getType();
    }
}
