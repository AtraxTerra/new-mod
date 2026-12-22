package com.trolmastercard.sexmod.registry;

import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GirlType;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Entity types, attributes and spawn placements. Biome spawns are data driven (neoforge/biome_modifier). */
public final class ModEntities {
   private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Main.MOD_ID);
   public static final Map<GirlType, DeferredHolder<EntityType<?>, EntityType<GirlEntity>>> GIRLS = new EnumMap<>(GirlType.class);

   static {
      for (GirlType girl : GirlType.values()) {
         MobCategory category = girl == GirlType.MANGLELIE ? MobCategory.AMBIENT : MobCategory.CREATURE;
         GIRLS.put(girl, ENTITIES.registerEntityType(girl.id(),
            (type, level) -> new GirlEntity(type, level, girl), category,
            builder -> builder.sized(girl.width, girl.height).clientTrackingRange(4)));
      }
   }

   private ModEntities() {
   }

   public static void register(IEventBus modBus) {
      ENTITIES.register(modBus);
      modBus.addListener(ModEntities::createAttributes);
      modBus.addListener(ModEntities::registerSpawnPlacements);
   }

   private static void createAttributes(EntityAttributeCreationEvent event) {
      GIRLS.forEach((girl, type) -> event.put(type.get(), GirlEntity.createAttributes(girl).build()));
   }

   private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
      for (GirlType girl : new GirlType[]{GirlType.SLIME, GirlType.BEE}) {
         event.register(GIRLS.get(girl).get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
      }
      event.register(GIRLS.get(GirlType.MANGLELIE).get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
         Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
   }
}
