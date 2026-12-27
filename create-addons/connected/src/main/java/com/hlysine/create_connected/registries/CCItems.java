package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.config.FeatureCategory;
import com.hlysine.create_connected.config.FeatureToggle;
import com.hlysine.create_connected.content.brassgearbox.VerticalBrassGearboxItem;
import com.hlysine.create_connected.content.kineticbattery.ChargedKineticBatteryItem;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedTransmitterItem;
import com.hlysine.create_connected.content.parallelgearbox.VerticalParallelGearboxItem;
import com.hlysine.create_connected.content.redstonelinkwildcard.RedstoneLinkWildcardItem;
import com.hlysine.create_connected.content.sixwaygearbox.VerticalSixWayGearboxItem;
import com.hlysine.create_connected.registrate.ItemEntry;
import com.hlysine.create_connected.registrate.Registrate;
import com.zurrtum.create.content.processing.sequenced.SequencedAssemblyItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class CCItems {

    private static final Registrate REGISTRATE = CreateConnected.getRegistrate();

    public static final ItemEntry<Item> CONTROL_CHIP =
            REGISTRATE.item("control_chip", Item::new)
                    .register();

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_CONTROL_CHIP =
            REGISTRATE.item("incomplete_control_chip", SequencedAssemblyItem::new)
                    .register();

    public static final ItemEntry<RedstoneLinkWildcardItem> REDSTONE_LINK_WILDCARD =
            REGISTRATE.item("redstone_link_wildcard", RedstoneLinkWildcardItem::new)
                    .transform(FeatureToggle.register(FeatureCategory.REDSTONE))
                    .register();

    public static final ItemEntry<VerticalParallelGearboxItem> VERTICAL_PARALLEL_GEARBOX =
            REGISTRATE.item("vertical_parallel_gearbox", VerticalParallelGearboxItem::new)
                    .transform(FeatureToggle.registerDependent(CCBlocks.PARALLEL_GEARBOX))
                    .register();

    public static final ItemEntry<VerticalSixWayGearboxItem> VERTICAL_SIX_WAY_GEARBOX =
            REGISTRATE.item("vertical_six_way_gearbox", VerticalSixWayGearboxItem::new)
                    .transform(FeatureToggle.registerDependent(CCBlocks.SIX_WAY_GEARBOX))
                    .register();

    public static final ItemEntry<VerticalBrassGearboxItem> VERTICAL_BRASS_GEARBOX =
            REGISTRATE.item("vertical_brass_gearbox", VerticalBrassGearboxItem::new)
                    .transform(FeatureToggle.registerDependent(CCBlocks.BRASS_GEARBOX))
                    .register();

    @SuppressWarnings("removal")
    @Deprecated(forRemoval = true, since = "1.3.0")
    public static final ItemEntry<ChargedKineticBatteryItem> CHARGED_KINETIC_BATTERY =
            REGISTRATE.item("charged_kinetic_battery", ChargedKineticBatteryItem::new)
                    .transform(FeatureToggle.registerDependent(CCBlocks.KINETIC_BATTERY))
                    .register();

    public static final ItemEntry<LinkedTransmitterItem> LINKED_TRANSMITTER =
            REGISTRATE.item("linked_transmitter", LinkedTransmitterItem::new)
                    .transform(FeatureToggle.register(FeatureCategory.REDSTONE))
                    .register();

    public static final ItemEntry<Item> MUSIC_DISC_ELEVATOR =
            REGISTRATE.item("music_disc_elevator", Item::new)
                    .properties(p -> p.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(CCJukeboxSongs.ELEVATOR))
                    .register();

    public static final ItemEntry<Item> MUSIC_DISC_INTERLUDE =
            REGISTRATE.item("music_disc_interlude", Item::new)
                    .properties(p -> p.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(CCJukeboxSongs.INTERLUDE))
                    .register();

    public static void register() {
    }
}
