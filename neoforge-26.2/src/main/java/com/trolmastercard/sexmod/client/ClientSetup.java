package com.trolmastercard.sexmod.client;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only registrations. */
@EventBusSubscriber(modid = Main.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
   private ClientSetup() {
   }

   @SubscribeEvent
   public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
      ModEntities.GIRLS.forEach((girl, type) -> event.registerEntityRenderer(type.get(),
         context -> new GeoEntityRenderer<>(context, new DefaultedEntityGeoModel<>(Main.id(girl.id())))));
   }
}
