package fr.atraxterra.copycats.client;

import com.zurrtum.create.client.AllModels;
import com.zurrtum.create.client.catnip.lang.FontHelper.Palette;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import fr.atraxterra.copycats.Copycats;
import fr.atraxterra.copycats.block.Copycat;
import fr.atraxterra.copycats.block.CopycatBoardBlock;
import fr.atraxterra.copycats.block.LayeredCopycatBlock;
import fr.atraxterra.copycats.block.MultiCopycatBlock;
import fr.atraxterra.copycats.registry.CopycatBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

@Mod(value = Copycats.ID, dist = Dist.CLIENT)
public class CopycatsClient {
    public CopycatsClient(final IEventBus bus) {
        bus.addListener(CopycatsClient::registerModels);
        bus.addListener((final FMLClientSetupEvent event) -> event.enqueueWork(CopycatsClient::registerTooltips));
    }

    /**
     * This comes before the models are loaded, on the main thread
     */
    private static void registerModels(final RegisterColorHandlersEvent.BlockTintSources event) {
        for (final DeferredHolder<Block, ? extends Block> holder : CopycatBlocks.BLOCKS.getEntries()) {
            if (holder.get() instanceof final Copycat copycat) {
                AllModels.register(copycat.self(), CopycatShapeModel::new);
                event.register(CopycatTint.all(event.getBlockColors(), copycat.slots().size()), copycat.self());
            }
        }
    }

    private static void registerTooltips() {
        for (final DeferredHolder<Item, ? extends Item> holder : CopycatBlocks.ITEMS.getEntries()) {
            final Item item = holder.get();
            TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, Palette.STANDARD_CREATE));

            if (item instanceof final BlockItem block && block.getBlock().asItem() == item) {
                ItemDescription.useKey(item, switch (block.getBlock()) {
                    case final LayeredCopycatBlock layered -> "block.copycats.growing_copycat";
                    case final MultiCopycatBlock multi -> "block.copycats.growing_copycat";
                    case final CopycatBoardBlock board -> "block.copycats.growing_copycat";
                    case final TrapDoorBlock trapdoor -> "block.copycats.opening_copycat";
                    case final FenceGateBlock gate -> "block.copycats.opening_copycat";
                    default -> "block.copycats.copycat";
                });
            }
        }
    }
}
