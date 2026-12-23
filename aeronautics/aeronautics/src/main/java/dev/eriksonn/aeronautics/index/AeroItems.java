package dev.eriksonn.aeronautics.index;

import java.util.function.UnaryOperator;
import com.zurrtum.create.AllItems;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.core.ItemEntry;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.content.components.Levitating;
import dev.eriksonn.aeronautics.content.items.AviatorsGogglesItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class AeroItems {
	private static final SimulatedRegistrate REGISTRATE = Aeronautics.getRegistrate();

	public static final ItemEntry<AviatorsGogglesItem> AVIATORS_GOGGLES = REGISTRATE
					.item("aviators_goggles", AviatorsGogglesItem::new)
					.register();

	public static ItemEntry<Item> MUSIC_DISC_CLOUD_SKIPPER =
			REGISTRATE.item("music_disc_cloud_skipper", Item::new)
					.properties(p -> p
							.stacksTo(1)
							.rarity(Rarity.RARE)
							.jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, Aeronautics.path("cloud_skipper")))
							.component(AeroDataComponents.LEVITATING, Levitating.DEFAULT)
					)
					.register();

	public static ItemEntry<Item> ENDSTONE_POWDER = ingredient("end_stone_powder", p -> p
			.component(AeroDataComponents.LEVITATING, Levitating.END_STONE));

	private static ItemEntry<Item> ingredient(final String name, UnaryOperator<Item.Properties> poperator) {
		return REGISTRATE.item(name, Item::new)
				.properties(poperator)
				.register();
	}

	public static void init() {}
}
