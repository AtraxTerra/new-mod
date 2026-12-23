package com.ldtteam.structurize.datagen;

import net.minecraft.world.level.block.entity.BlockEntityTypes;
import com.ldtteam.domumornamentum.entity.block.ModBlockEntityTypes;
import com.ldtteam.domumornamentum.util.Constants;
import com.ldtteam.structurize.tag.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Datagen provider for Block Entity Tags
 */
public class BlockEntityTagProvider extends TagsProvider<BlockEntityType<?>>
{

    public BlockEntityTagProvider(
      final PackOutput output,
      final ResourceKey<? extends Registry<BlockEntityType<?>>> key,
      final CompletableFuture<HolderLookup.Provider> provider)
    {
        super(output, key, provider, Constants.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider)
    {
        this.tag(ModTags.SUBSTITUTION_ABSORB_WHITELIST)
          .add(BuiltInRegistries.BLOCK_ENTITY_TYPE.getResourceKey(BlockEntityTypes.CHEST).orElseThrow())
          .add(BuiltInRegistries.BLOCK_ENTITY_TYPE.getResourceKey(BlockEntityTypes.SIGN).orElseThrow())
          .add(BuiltInRegistries.BLOCK_ENTITY_TYPE.getResourceKey(BlockEntityTypes.LECTERN).orElseThrow())
          .add(ModBlockEntityTypes.MATERIALLY_TEXTURED.getKey());
    }
}
