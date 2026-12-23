package dev.simulated_team.simulated.index;

import com.zurrtum.create.content.processing.sequenced.SequencedAssemblyItem;
import dev.simulated_team.simulated.registrate.core.Registrate;
import dev.simulated_team.simulated.registrate.core.ItemBuilder;
import dev.simulated_team.simulated.registrate.core.ItemEntry;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.entities.diagram.DiagramItem;
import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueItem;
import dev.simulated_team.simulated.content.items.plunger_launcher.PlungerLauncherItem;
import dev.simulated_team.simulated.content.items.rope.RopeItem.RopeItem;
import dev.simulated_team.simulated.content.items.spring.SpringItem;
import dev.simulated_team.simulated.content.physics_staff.PhysicsStaffItem;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.simulated_tab.CreativeTabItemTransforms;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.Tags;

public class SimItems {
    public static final SimulatedRegistrate REGISTRATE = Simulated.getRegistrate();

    public static final ItemEntry<DiagramItem> CONTRAPTION_DIAGRAM =
            REGISTRATE.item("contraption_diagram", DiagramItem::new)
                    .register();

    public static final ItemEntry<SpringItem> SPRING =
            REGISTRATE.item("spring", SpringItem::new)
                    .properties(p -> p.component(SimDataComponents.BOUNCINESS, 1f))
                    .register();

    public static ItemEntry<RopeItem> ROPE_COUPLING = REGISTRATE
            .item("rope_coupling", RopeItem::new)
            .register();

    public static ItemEntry<Item> GYRO_MECHANISM = ingredient("gyroscopic_mechanism");

    public static ItemEntry<SequencedAssemblyItem> INCOMPLETE_GYRO_MECHANISM =
            REGISTRATE.item("incomplete_gyroscopic_mechanism", SequencedAssemblyItem::new)
                    .transform(CreativeTabItemTransforms.VisibilityType.INVISIBLE.applyItem())
                    .register();

    public static final ItemEntry<Item> ENGINE_ASSEMBLY = ingredient("engine_assembly");

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_ENGINE_ASSEMBLY =
            REGISTRATE.item("incomplete_engine_assembly", SequencedAssemblyItem::new)
                    .transform(CreativeTabItemTransforms.VisibilityType.INVISIBLE.applyItem())
                    .register();

    static { REGISTRATE.addExtraItem(Identifier.withDefaultNamespace("slime_ball")); }

    public static final ItemEntry<HoneyGlueItem> HONEY_GLUE =
            REGISTRATE.item("honey_glue", HoneyGlueItem::new)
                    .properties(p -> p.stacksTo(1)
                            .durability(100))
                    .register();

    public static final ItemEntry<PhysicsStaffItem> PHYSICS_STAFF =
            REGISTRATE.item("creative_physics_staff", PhysicsStaffItem::new)
                    .properties(p -> p.rarity(Rarity.EPIC).stacksTo(1))
                    .register();

    public static final ItemEntry<PlungerLauncherItem> PLUNGER_LAUNCHER =
            REGISTRATE.item("plunger_launcher", PlungerLauncherItem::new)
                    .properties(p -> p.stacksTo(1).durability(200))
                    .register();

    private static ItemEntry<Item> ingredient(final String name) {
        return REGISTRATE.item(name, Item::new)
                .register();
    }

    private static ItemBuilder<Item, Registrate> ingredientNoRegister(final String name) {
        return REGISTRATE.item(name, Item::new);
    }

    public static void register() {

    }
}
