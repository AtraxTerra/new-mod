package com.ldtteam.structurize.datagen;

import net.minecraft.world.entity.EntityTypes;
import com.ldtteam.structurize.api.constants.Constants;
import com.ldtteam.structurize.tag.ModTags;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.CompletableFuture;

/**
 * Datagen provider for Entity Tags
 */
public class EntityTagProvider extends TagsProvider<EntityType<?>>
{
    public EntityTagProvider(final PackOutput output,
        final ResourceKey<? extends Registry<EntityType<?>>> key,
        final CompletableFuture<Provider> future)
    {
        super(output, key, future, Constants.MOD_ID);
    }

    @Override
    protected void addTags(final Provider provider)
    {
        tag(ModTags.PREVIEW_TICKING_ENTITIES).add(EntityTypes.ARMOR_STAND.builtInRegistryHolder().key())
            .add(EntityTypes.END_CRYSTAL.builtInRegistryHolder().key())
            .add(EntityTypes.BLOCK_DISPLAY.builtInRegistryHolder().key())
            .add(EntityTypes.ITEM_DISPLAY.builtInRegistryHolder().key())
            .add(EntityTypes.TEXT_DISPLAY.builtInRegistryHolder().key())
            .add(EntityTypes.FURNACE_MINECART.builtInRegistryHolder().key())
            .add(EntityTypes.OMINOUS_ITEM_SPAWNER.builtInRegistryHolder().key());
    }
}
