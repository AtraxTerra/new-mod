package com.aesefficio.interiors.client;

import java.util.List;

import com.aesefficio.interiors.CreateInteriors;
import com.aesefficio.interiors.content.registry.CIBlocks;
import com.aesefficio.interiors.content.registry.CIEntities;
import com.zurrtum.create.client.catnip.lang.FontHelper.Palette;
import com.zurrtum.create.client.content.contraptions.actors.seat.SeatRenderer;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.TooltipModifier;

import net.minecraft.world.level.ItemLike;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = CreateInteriors.ID, dist = Dist.CLIENT)
public final class InteriorsClient {
	public InteriorsClient(IEventBus modBus) {
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
				event.registerEntityRenderer(CIEntities.BIG_SEAT.get(), SeatRenderer::new));
		modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(InteriorsClient::registerTooltips));
	}

	private static void registerTooltips() {
		CIBlocks.CHAIRS.values().forEach(chair -> tooltip(chair, "block.interiors.chair"));
		CIBlocks.FLOOR_CHAIRS.values().forEach(chair -> tooltip(chair, "block.interiors.chair"));
		CIBlocks.CUSHION_BLOCKS.values().forEach(cushion -> tooltip(cushion, "block.interiors.cushion"));
		tooltip(CIBlocks.KELP_SEAT, "block.create.seat");
		List.of(CIBlocks.KELP_CHAIR, CIBlocks.KELP_FLOOR_CHAIR).forEach(chair -> tooltip(chair, "block.interiors.chair"));
	}

	private static void tooltip(ItemLike item, String key) {
		TooltipModifier.REGISTRY.register(item.asItem(), new ItemDescription.Modifier(item.asItem(), Palette.STANDARD_CREATE));
		ItemDescription.useKey(item, key);
	}
}
