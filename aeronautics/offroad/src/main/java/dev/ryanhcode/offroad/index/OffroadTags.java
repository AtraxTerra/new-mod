package dev.ryanhcode.offroad.index;

import com.zurrtum.create.AllBlocks;
import dev.ryanhcode.offroad.Offroad;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class OffroadTags {

	public static class BlockTags {
		private static TagKey<Block> create(final String path) {
			return TagKey.create(Registries.BLOCK, Offroad.path(path));
		}

	}

	public static class ItemTags {
		private static TagKey<Item> create(final String path) {
			return TagKey.create(Registries.ITEM, Offroad.path(path));
		}

	}
}
