package fr.atraxterra.copycats;

import com.zurrtum.create.AllInteractionBehaviours;
import fr.atraxterra.copycats.registry.CopycatBlockEntities;
import fr.atraxterra.copycats.registry.CopycatBlocks;
import fr.atraxterra.copycats.registry.CopycatTab;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(Copycats.ID)
public class Copycats {
    public static final String ID = "copycats";

    public Copycats(final IEventBus bus) {
        CopycatBlocks.BLOCKS.register(bus);
        CopycatBlocks.ITEMS.register(bus);
        CopycatBlockEntities.TYPES.register(bus);
        CopycatTab.TABS.register(bus);
        bus.addListener(Copycats::setup);
    }

    /**
     * Trapdoors also open on moving contraptions. Create does this by itself for the fence gates, by their tag
     */
    private static void setup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> AllInteractionBehaviours.register(AllInteractionBehaviours.TRAPDOOR, CopycatBlocks.TRAPDOOR.get()));
    }

    public static Identifier id(final String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
