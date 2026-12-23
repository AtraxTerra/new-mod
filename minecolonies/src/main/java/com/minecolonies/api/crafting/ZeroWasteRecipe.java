package com.minecolonies.api.crafting;

import com.minecolonies.api.crafting.registry.ModRecipeSerializer;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * A shapeless recipe that does not have crafting remainders.
 */
public class ZeroWasteRecipe extends ShapelessRecipe
{
    public static final MapCodec<ZeroWasteRecipe> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
        .group(ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.output),
            Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(recipe -> recipe.inputs))
        .apply(builder, ZeroWasteRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ZeroWasteRecipe> STREAM_CODEC = StreamCodec.composite(ItemStackTemplate.STREAM_CODEC,
        recipe -> recipe.output,
        Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
        recipe -> recipe.inputs,
        ZeroWasteRecipe::new);

    private final ItemStackTemplate output;
    private final List<Ingredient>  inputs;

    public ZeroWasteRecipe(@NotNull final ItemStackTemplate output, @NotNull final List<Ingredient> inputs)
    {
        super(new Recipe.CommonInfo(true), new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""), output, inputs);
        this.output = output;
        this.inputs = inputs;
    }

    @NotNull
    @Override
    public NonNullList<ItemStack> getRemainingItems(@NotNull final CraftingInput input)
    {
        final NonNullList<ItemStack> remainingItems = super.getRemainingItems(input);
        Collections.fill(remainingItems, ItemStack.EMPTY);
        return remainingItems;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @NotNull
    @Override
    public RecipeSerializer<ShapelessRecipe> getSerializer()
    {
        return (RecipeSerializer) ModRecipeSerializer.ZeroWasteRecipeSerializer.get();
    }
}
