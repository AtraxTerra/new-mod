package com.trolmastercard.sexmod.registry;

import com.trolmastercard.sexmod.Main;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The potion and its effect; {@code CommonEvents} makes it start vanilla breeding on farm animals. */
public final class ModEffects {
   private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Main.MOD_ID);
   private static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, Main.MOD_ID);

   public static final DeferredHolder<MobEffect, MobEffect> HORNY = EFFECTS.register("horny_potion",
      () -> new MobEffect(MobEffectCategory.BENEFICIAL, 16736968) {});
   public static final DeferredHolder<Potion, Potion> HORNY_POTION = POTIONS.register("horny_potion",
      () -> new Potion("horny_potion", new MobEffectInstance(HORNY, 3600), new MobEffectInstance(MobEffects.NAUSEA, 200, 1)));

   private ModEffects() {
   }

   public static void register(IEventBus modBus) {
      EFFECTS.register(modBus);
      POTIONS.register(modBus);
   }
}
