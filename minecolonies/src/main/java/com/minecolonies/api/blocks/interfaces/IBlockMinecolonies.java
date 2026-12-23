package com.minecolonies.api.blocks.interfaces;

import com.minecolonies.api.util.constant.Constants;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface IBlockMinecolonies<B extends IBlockMinecolonies<B>>
{
    /**
     * Registery block at gameregistry.
     *
     * @param registry the registry to use.
     * @return the block itself.
     */
    B registerBlock(final Registry<Block> registry);

    /**
     * Registery block at gameregistry.
     *
     * @param registry   the registry to use.
     * @param properties the item properties.
     */
    void registerBlockItem(final Registry<Item> registry, final Item.Properties properties);

    /**
     * Get the registry name of the block.
     * @return the registry name.
     */
    Identifier getRegistryName();

    /**
     * Properties of a block with the given name, blocks need to know their id when they are created.
     */
    static BlockBehaviour.Properties properties(final String name)
    {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name)));
    }

    /**
     * Properties of the item which places this block.
     */
    default Item.Properties itemProperties(final Item.Properties properties)
    {
        return properties.setId(ResourceKey.create(Registries.ITEM, getRegistryName())).useBlockDescriptionPrefix();
    }
}
