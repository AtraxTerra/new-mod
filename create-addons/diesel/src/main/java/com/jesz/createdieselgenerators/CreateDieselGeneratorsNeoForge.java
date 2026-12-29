// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators;

import com.jesz.createdieselgenerators.compat.computercraft.ComputerPeripherals;
import com.jesz.createdieselgenerators.events.ModEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

/**
 * The blocks, items and recipes are not registered from here but from {@link CreateDieselGeneratorsPlugin} and
 * {@link CreateDieselGeneratorsEntrypoints}: Create Fly runs its addons at the moment its own registries are open.
 */
@Mod(CreateDieselGenerators.ID)
public final class CreateDieselGeneratorsNeoForge {
    public CreateDieselGeneratorsNeoForge(IEventBus modBus, ModContainer container) {
        CDGConfig.register(container);
        modBus.addListener(ModEvents::registerCapabilities);
        if (ModList.get().isLoaded("computercraft"))
            modBus.addListener(ComputerPeripherals::register);
    }
}
