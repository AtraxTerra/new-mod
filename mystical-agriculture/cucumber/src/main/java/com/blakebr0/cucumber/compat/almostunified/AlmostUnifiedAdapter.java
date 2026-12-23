package com.blakebr0.cucumber.compat.almostunified;

import com.blakebr0.cucumber.Cucumber;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;

/**
 * Uses reflection as there is no Almost Unified api to compile against for this Minecraft version
 */
public class AlmostUnifiedAdapter {
    public static boolean isLoaded() {
        return ModList.get().isLoaded("almostunified");
    }

    public static Item getPreferredItemForTag(String tagId) {
        if (isLoaded()) {
            return Adapter.getPreferredItemForTag(ItemTags.create(Identifier.parse(tagId)));
        }

        return null;
    }

    private static class Adapter {
        private static Object instance;
        private static Method getTagTargetItem;

        static {
            try {
                var api = Class.forName("com.almostreliable.unified.api.AlmostUnified");
                getTagTargetItem = api.getMethod("getTagTargetItem", TagKey.class);
                instance = api.getField("INSTANCE").get(null);
            } catch (ReflectiveOperationException e) {
                getTagTargetItem = null;
                Cucumber.LOGGER.error("Unsupported Almost Unified version, its preferred items will not be used", e);
            }
        }

        private static Item getPreferredItemForTag(TagKey<Item> tag) {
            if (getTagTargetItem == null)
                return null;

            try {
                return (Item) getTagTargetItem.invoke(instance, tag);
            } catch (ReflectiveOperationException e) {
                Cucumber.LOGGER.error("Could not get the preferred item of tag {}", tag.location(), e);
                return null;
            }
        }
    }
}
