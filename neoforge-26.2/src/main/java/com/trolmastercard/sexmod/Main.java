package com.trolmastercard.sexmod;

import com.mojang.logging.LogUtils;
import com.trolmastercard.sexmod.event.CommonEvents;
import com.trolmastercard.sexmod.registry.ModEffects;
import com.trolmastercard.sexmod.registry.ModEntities;
import com.trolmastercard.sexmod.registry.ModItems;
import com.trolmastercard.sexmod.registry.ModSounds;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/** Mod entry point: registers content on the mod bus and prints the authors' banner. */
@Mod(Main.MOD_ID)
public class Main {
   public static final String MOD_ID = "sexmod";
   public static final Logger LOGGER = LogUtils.getLogger();

   public Main(IEventBus modBus, ModContainer container) {
      printBanner(container.getModInfo().getVersion().toString());
      ModSounds.register(modBus);
      ModEntities.register(modBus);
      ModItems.register(modBus);
      ModEffects.register(modBus);
      NeoForge.EVENT_BUS.register(CommonEvents.class);
   }

   public static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath(MOD_ID, path);
   }

   /** Required by the upstream license terms: do not remove. */
   private static void printBanner(String version) {
      try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(Main.class.getResourceAsStream("/banner.txt"), StandardCharsets.UTF_8))) {
         reader.lines().forEach(line -> LOGGER.info(line.replace("%VERSION%", version)));
      } catch (IOException | NullPointerException e) {
         LOGGER.warn("Could not read banner.txt", e);
      }
   }
}
