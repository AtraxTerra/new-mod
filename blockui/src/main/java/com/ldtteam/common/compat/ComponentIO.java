package com.ldtteam.common.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

/**
 * Text components to and from json strings.
 */
public final class ComponentIO
{
    private ComponentIO()
    {
    }

    public static String toJson(final Component component, final HolderLookup.Provider provider)
    {
        return ComponentSerialization.CODEC.encodeStart(provider.createSerializationContext(JsonOps.INSTANCE), component).getOrThrow().toString();
    }

    public static @Nullable MutableComponent fromJson(final String json, final HolderLookup.Provider provider)
    {
        return json.isEmpty() ? null : fromJson(JsonParser.parseString(json), provider);
    }

    public static @Nullable MutableComponent fromJson(final JsonElement json, final HolderLookup.Provider provider)
    {
        return json.isJsonNull() ? null
            : ComponentSerialization.CODEC.parse(provider.createSerializationContext(JsonOps.INSTANCE), json).getOrThrow().copy();
    }
}
