package com.trolmastercard.sexmod.registry;

import com.google.gson.JsonParser;
import com.trolmastercard.sexmod.Main;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/**
 * Registers one event per entry of the bundled sounds.json. Events are named
 * {@code <group>.<file><n>} (e.g. {@code girls.jenny.giggle.giggle0}); the group is the lookup key.
 */
public final class ModSounds {
   private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Main.MOD_ID);
   private static final Map<String, List<DeferredHolder<SoundEvent, SoundEvent>>> GROUPS = new TreeMap<>();

   private ModSounds() {
   }

   public static void register(IEventBus modBus) {
      try (Reader reader = new InputStreamReader(
            Main.class.getResourceAsStream("/assets/sexmod/sounds.json"), StandardCharsets.UTF_8)) {
         for (String name : JsonParser.parseReader(reader).getAsJsonObject().keySet()) {
            GROUPS.computeIfAbsent(name.substring(0, name.lastIndexOf('.')), k -> new ArrayList<>())
               .add(SOUNDS.register(name, id -> SoundEvent.createVariableRangeEvent(id)));
         }
      } catch (IOException e) {
         throw new IllegalStateException("Could not read sounds.json", e);
      }
      SOUNDS.register(modBus);
   }

   /** A random variant of the group, or null when the group does not exist. */
   public static @Nullable SoundEvent random(String group, RandomSource random) {
      List<DeferredHolder<SoundEvent, SoundEvent>> sounds = GROUPS.get(group);
      return sounds == null ? null : sounds.get(random.nextInt(sounds.size())).get();
   }
}
