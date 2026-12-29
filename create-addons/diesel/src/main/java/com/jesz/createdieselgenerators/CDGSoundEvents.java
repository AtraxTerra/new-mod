// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators;

import com.jesz.createdieselgenerators.registrate.entry.RegistryEntry;
import net.minecraft.sounds.SoundEvent;

import static com.jesz.createdieselgenerators.CreateDieselGenerators.REGISTRATE;

public class CDGSoundEvents {
    public static RegistryEntry<SoundEvent, SoundEvent> ENGINE_NORMAL;

    public static void register() {
        ENGINE_NORMAL = REGISTRATE.soundEvent("engine_normal");
    }
}
