package com.aesefficio.interiors.content.registry;

import com.aesefficio.interiors.CreateInteriors;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CITab {
	private static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateInteriors.ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = REGISTER.register("main", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.interiors"))
			.icon(() -> new ItemStack(CIBlocks.CHAIRS.get(DyeColor.RED)))
			.displayItems((parameters, output) -> CIBlocks.items().forEach(item -> output.accept(item.get())))
			.build());

	public static void register(IEventBus modBus) {
		REGISTER.register(modBus);
	}
}
