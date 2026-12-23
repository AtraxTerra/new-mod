package com.ldtteam.domumornamentum.datagen.floatingcarpet;

import com.ldtteam.domumornamentum.block.ModBlocks;
import com.ldtteam.domumornamentum.block.decorative.FloatingCarpetBlock;
import com.ldtteam.domumornamentum.util.Constants;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

import java.util.HashMap;
import java.util.Map;

import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jspecify.annotations.NonNull;

public class FloatingCarpetRecipeProvider extends RecipeProvider {

    public FloatingCarpetRecipeProvider(Provider lookupProvider, RecipeOutput recipeOutput) {
        super(lookupProvider, recipeOutput);
    }

    @Override
    protected void buildRecipes() {
        final Map<DyeColor, Block> wools = new HashMap<>();
        wools.put(DyeColor.WHITE, Blocks.WOOL.white());
        wools.put(DyeColor.LIGHT_GRAY, Blocks.WOOL.lightGray());
        wools.put(DyeColor.GRAY, Blocks.WOOL.gray());
        wools.put(DyeColor.BLACK, Blocks.WOOL.black());
        wools.put(DyeColor.BROWN, Blocks.WOOL.brown());
        wools.put(DyeColor.RED, Blocks.WOOL.red());
        wools.put(DyeColor.ORANGE, Blocks.WOOL.orange());
        wools.put(DyeColor.YELLOW, Blocks.WOOL.yellow());
        wools.put(DyeColor.LIME, Blocks.WOOL.lime());
        wools.put(DyeColor.GREEN, Blocks.WOOL.green());
        wools.put(DyeColor.CYAN, Blocks.WOOL.cyan());
        wools.put(DyeColor.LIGHT_BLUE, Blocks.WOOL.lightBlue());
        wools.put(DyeColor.BLUE, Blocks.WOOL.blue());
        wools.put(DyeColor.PURPLE, Blocks.WOOL.purple());
        wools.put(DyeColor.MAGENTA, Blocks.WOOL.magenta());
        wools.put(DyeColor.PINK, Blocks.WOOL.pink());

        for (final FloatingCarpetBlock block : ModBlocks.getInstance().getFloatingCarpets()) {
            final DyeColor color = block.getColor();
            final ShapelessRecipeBuilder builder = this.shapeless(RecipeCategory.DECORATIONS, block, 3);
            builder.requires(wools.get(color), 2);
            builder.requires(Tags.Items.STRINGS);
            builder.group("floating_carpets");
            builder.unlockedBy("has_string", this.has(Tags.Items.STRINGS));
            builder.unlockedBy("has_wool", this.has(wools.get(color)));
            builder.save(this.output, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, BuiltInRegistries.BLOCK.getKey(block).getPath())));
        }
    }

    public static void register(GatherDataEvent.Server event)
    {
        event.addProvider(new RecipeProvider.Runner(event.getGenerator().getPackOutput(), event.getLookupProvider()) {
            @Override
            protected @NonNull RecipeProvider createRecipeProvider(net.minecraft.core.HolderLookup.@NonNull Provider registries, @NonNull RecipeOutput output) {
                return new FloatingCarpetRecipeProvider(registries, output);
            }
            @Override
            public @NonNull String getName() { return "FloatingCarpetRecipeProvider"; }
        });
    }

}
