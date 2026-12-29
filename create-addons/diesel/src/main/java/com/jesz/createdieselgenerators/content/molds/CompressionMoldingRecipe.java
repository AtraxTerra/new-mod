// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.content.molds;

import com.jesz.createdieselgenerators.CDGRecipes;
import com.jesz.createdieselgenerators.recipe.CDGBasinRecipe;
import com.jesz.createdieselgenerators.recipe.CDGProcessingRecipe;
import com.jesz.createdieselgenerators.recipe.CDGRecipeParams;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zurrtum.create.content.processing.basin.BasinInput;
import com.zurrtum.create.content.processing.recipe.SizedIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class CompressionMoldingRecipe extends CDGBasinRecipe {
    public static final MapCodec<CompressionMoldingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        CDGRecipeParams.MAP_CODEC.forGetter(CDGProcessingRecipe::params),
        Identifier.CODEC.fieldOf("mold").forGetter(CompressionMoldingRecipe::mold)
    ).apply(instance, CompressionMoldingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CompressionMoldingRecipe> STREAM_CODEC = StreamCodec.composite(
        CDGRecipeParams.STREAM_CODEC,
        CDGProcessingRecipe::params,
        Identifier.STREAM_CODEC,
        CompressionMoldingRecipe::mold,
        CompressionMoldingRecipe::new
    );

    public static final RecipeSerializer<CompressionMoldingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final Identifier mold;
    public final MoldType moldType;

    public CompressionMoldingRecipe(CDGRecipeParams params, Identifier mold) {
        super(params);
        this.mold = mold;
        this.moldType = MoldType.findById(mold);
    }

    public Identifier mold() {
        return mold;
    }

    /** With the mold and one for each item: a recipe with a mold goes before one of Create with the same items. */
    @Override
    public int getIngredientSize() {
        int size = 1 + fluidIngredients().size();
        for (SizedIngredient ingredient : ingredients())
            size += ingredient.getCount();
        return size;
    }

    @Override
    protected boolean allows(BasinInput input) {
        if (moldType == null)
            return false;
        Container items = input.items();
        for (int slot = 0; slot < items.getContainerSize(); slot++) {
            ItemStack stack = items.getItem(slot);
            if (stack.getItem() instanceof MoldItem && MoldItem.getMold(stack) == moldType)
                return true;
        }
        return false;
    }

    @Override
    public RecipeSerializer<CompressionMoldingRecipe> getSerializer() {
        return CDGRecipes.COMPRESSION_MOLDING.getSerializer();
    }

    @Override
    public RecipeType<CompressionMoldingRecipe> getType() {
        return CDGRecipes.COMPRESSION_MOLDING.getType();
    }
}
