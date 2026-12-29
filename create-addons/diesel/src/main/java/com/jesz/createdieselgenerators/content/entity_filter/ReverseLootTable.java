// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.content.entity_filter;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Map;

public class ReverseLootTable {
    private static volatile Map<Item, List<EntityType<?>>> loaded = Map.of();
    private static volatile Map<Item, List<EntityType<?>>> synced = Map.of();

    public static Map<Item, List<EntityType<?>>> getLoaded() {
        return loaded;
    }

    public static void setLoaded(Map<Item, List<EntityType<?>>> drops) {
        loaded = drops;
    }

    public static void setSynced(Map<Item, List<EntityType<?>>> drops) {
        synced = drops;
    }

    public static List<EntityType<?>> getSynced(Item item) {
        return synced.getOrDefault(item, List.of());
    }
}
