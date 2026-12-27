package com.hlysine.create_connected;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.zurrtum.create.platform.LegacyBlockEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ComponentSerialization;

import java.util.List;

/**
 * Lets blocks saved by the original mod, in schematics and in worlds, be read by this version.
 */
public final class LegacyData {

    private LegacyData() {
    }

    public static void register() {
        // positions, frequencies, filters: the same values as the blocks of Create
        LegacyBlockEntityData.registerNamespace(CreateConnected.MODID);
        LegacyBlockEntityData.registerFixer(CreateConnected.MODID + ":dashboard", LegacyData::dashboard);
    }

    /**
     * The lines used to be saved as JSON.
     */
    private static void dashboard(CompoundTag tag) {
        CompoundTag text = tag.getCompoundOrEmpty("text");
        for (String key : List.of("messages", "filtered_messages")) {
            if (!(text.get(key) instanceof ListTag lines))
                continue;
            ListTag converted = new ListTag();
            for (Tag line : lines) {
                Tag component = line instanceof StringTag(String json) ? fromJson(json) : null;
                if (component == null)
                    break;
                converted.add(component);
            }
            // an empty line of this version isn't JSON
            if (converted.size() == lines.size())
                text.put(key, converted);
        }
    }

    private static Tag fromJson(String json) {
        try {
            return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json))
                    .flatMap(component -> ComponentSerialization.CODEC.encodeStart(NbtOps.INSTANCE, component))
                    .result().orElse(null);
        } catch (JsonParseException e) {
            return null;
        }
    }
}
