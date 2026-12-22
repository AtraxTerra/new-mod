package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.registry.ModEffects;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Game-bus handlers for the potion. */
public final class CommonEvents {
   private CommonEvents() {
   }

   @SubscribeEvent
   public static void onBrewing(RegisterBrewingRecipesEvent event) {
      event.getBuilder().addMix(Potions.MUNDANE, Items.POPPY, ModEffects.HORNY_POTION);
   }

   @SubscribeEvent
   public static void onEntityTick(EntityTickEvent.Post event) {
      if (event.getEntity() instanceof Animal animal && !animal.level().isClientSide() && animal.hasEffect(ModEffects.HORNY)) {
         animal.removeEffect(ModEffects.HORNY);
         if (!animal.isBaby() && animal.canFallInLove()) {
            Player player = animal.level().getNearestPlayer(animal, 30.0);
            animal.setAge(0);
            animal.setInLove(player);
         }
      }
   }
}
