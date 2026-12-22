package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GirlType;
import com.trolmastercard.sexmod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Spawns a group of four kobolds on the clicked block. */
public class TribeEggItem extends Item {
   private static final int TRIBE_SIZE = 4;

   public TribeEggItem(Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResult useOn(UseOnContext context) {
      if (context.getLevel() instanceof ServerLevel level) {
         BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
         int spawned = 0;
         for (int i = 0; i < TRIBE_SIZE; i++) {
            GirlEntity kobold = ModEntities.GIRLS.get(GirlType.KOBOLD).get().spawn(level, pos, EntitySpawnReason.SPAWN_ITEM_USE);
            if (kobold != null) {
               kobold.setPersistenceRequired();
               spawned++;
            }
         }
         if (spawned == 0) {
            return InteractionResult.FAIL;
         }
         context.getItemInHand().consume(1, context.getPlayer());
      }
      return InteractionResult.SUCCESS;
   }
}
