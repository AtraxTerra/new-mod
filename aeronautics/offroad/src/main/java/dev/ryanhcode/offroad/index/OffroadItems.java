package dev.ryanhcode.offroad.index;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllItems;
import dev.simulated_team.simulated.registrate.core.ItemEntry;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.ryanhcode.offroad.Offroad;
import dev.ryanhcode.offroad.content.components.TireLike;
import dev.ryanhcode.offroad.content.items.tire.TireItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class OffroadItems {
    private static final SimulatedRegistrate REGISTRATE = Offroad.getRegistrate();

    public static final ItemEntry<TireItem> SMALL_TIRE = REGISTRATE.item("small_tire", TireItem::new)
            .properties(x -> x.component(OffroadDataComponents.TIRE, TireLike.SMALL_TIRE))
            .register();

    public static final ItemEntry<TireItem> TIRE = REGISTRATE.item("tire", TireItem::new)
            .properties(x -> x.component(OffroadDataComponents.TIRE, TireLike.TIRE))
            .register();

    public static final ItemEntry<TireItem> LARGE_TIRE = REGISTRATE.item("large_tire", TireItem::new)
            .properties(x -> x.component(OffroadDataComponents.TIRE, TireLike.LARGE_TIRE))
            .register();

    public static final ItemEntry<TireItem> MONSTROUS_TIRE = REGISTRATE.item("monstrous_tire", TireItem::new)
            .properties(x -> x.component(OffroadDataComponents.TIRE, TireLike.MONSTROUS_TIRE))
            .register();

    public static void init() {
    }
}
