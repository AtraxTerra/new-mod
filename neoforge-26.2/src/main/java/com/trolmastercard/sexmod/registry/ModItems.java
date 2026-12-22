package com.trolmastercard.sexmod.registry;

import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.item.TribeEggItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Items and the creative tab. */
public final class ModItems {
   private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Main.MOD_ID);
   private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Main.MOD_ID);

   public static final DeferredItem<TribeEggItem> TRIBE_EGG = ITEMS.registerItem("tribe_egg", TribeEggItem::new, p -> p.stacksTo(1));
   public static final DeferredItem<FishingRodItem> LUNA_ROD = ITEMS.registerItem("luna_rod", FishingRodItem::new, p -> p.durability(64));

   private ModItems() {
   }

   public static void register(IEventBus modBus) {
      ModEntities.GIRLS.forEach((girl, type) ->
         ITEMS.registerItem(girl.id() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
      TABS.register("main", () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.sexmod"))
         .icon(() -> TRIBE_EGG.get().getDefaultInstance())
         .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept((Item)item.get())))
         .build());
      ITEMS.register(modBus);
      TABS.register(modBus);
   }
}
