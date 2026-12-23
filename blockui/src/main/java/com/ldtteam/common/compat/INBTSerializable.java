package com.ldtteam.common.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;

/**
 * Object which can be written to and read from a tag. NeoForge replaced its own variant with value input/output.
 */
public interface INBTSerializable<T extends Tag>
{
    T serializeNBT(HolderLookup.Provider provider);

    void deserializeNBT(HolderLookup.Provider provider, T nbt);
}
