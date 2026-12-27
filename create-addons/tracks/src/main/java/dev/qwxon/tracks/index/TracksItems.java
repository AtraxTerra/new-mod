package dev.qwxon.tracks.index;

import dev.qwxon.tracks.Tracks;
import dev.qwxon.tracks.content.items.SuspensionKeyItem;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.core.ItemEntry;
import dev.simulated_team.simulated.registrate.simulated_tab.CreativeTabItemTransforms.VisibilityType;
import net.minecraft.world.item.Item;

public class TracksItems {
    private static final SimulatedRegistrate REGISTRATE = Tracks.getRegistrate();

    public static final ItemEntry<Item> SMALL_SUSPENSION_TRACK = REGISTRATE.item("small_suspension_track", Item::new).register();
    public static final ItemEntry<Item> SUSPENSION_TRACK = hidden("suspension_track");
    public static final ItemEntry<Item> LARGE_SUSPENSION_TRACK = hidden("large_suspension_track");

    public static final ItemEntry<Item> SMALL_TRACK_DRIVE_WHEEL = REGISTRATE.item("small_track_drive_wheel", Item::new).register();
    public static final ItemEntry<Item> TRACK_DRIVE_WHEEL = hidden("track_drive_wheel");
    public static final ItemEntry<Item> LARGE_TRACK_DRIVE_WHEEL = hidden("large_track_drive_wheel");

    public static final ItemEntry<SuspensionKeyItem> SUSPENSION_KEY = REGISTRATE.item("suspension_key", p -> new SuspensionKeyItem(p.stacksTo(1))).register();

    /**
     * The bigger wheels have no recipe and are not in the creative tab, like in the original
     */
    private static ItemEntry<Item> hidden(final String name) {
        return REGISTRATE.item(name, Item::new).transform(VisibilityType.INVISIBLE.applyItem()).register();
    }

    public static void init() {
    }
}
