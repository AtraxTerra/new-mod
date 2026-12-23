package com.ldtteam.common.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

/**
 * Item stacks to and from tags, both directions support empty stacks.
 */
public final class StackIO
{
    private static final Logger LOGGER = LogUtils.getLogger();

    private StackIO()
    {
    }

    /**
     * @return serialized stack, empty tag for an empty stack
     */
    public static Tag save(final HolderLookup.Provider provider, final ItemStack stack)
    {
        return stack.isEmpty() ? new CompoundTag()
            : ItemStack.CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    /**
     * @return deserialized stack, empty if the tag is empty or not readable
     */
    public static ItemStack parse(final HolderLookup.Provider provider, final Tag tag)
    {
        if (tag instanceof final CompoundTag compound && compound.isEmpty())
        {
            return ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
            .resultOrPartial(error -> LOGGER.error("Tried to load invalid item: '{}'", error))
            .orElse(ItemStack.EMPTY);
    }
}
