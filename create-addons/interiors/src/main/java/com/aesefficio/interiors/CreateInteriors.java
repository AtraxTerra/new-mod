package com.aesefficio.interiors;

import com.aesefficio.interiors.content.registry.CIBlocks;
import com.aesefficio.interiors.content.registry.CIEntities;
import com.aesefficio.interiors.content.registry.CITab;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(CreateInteriors.ID)
public final class CreateInteriors {
	public static final String ID = "interiors";
	public static final String NAME = "Create: Interiors";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

	public CreateInteriors(IEventBus modBus) {
		CIEntities.register(modBus);
		CIBlocks.register(modBus);
		CITab.register(modBus);
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(CIBlocks::registerBehaviours));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}
}
