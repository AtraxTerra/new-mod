// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.compat.computercraft;

import com.jesz.createdieselgenerators.CDGBlockEntityTypes;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** The peripherals for ComputerCraft: this class is only touched when it is installed. */
public final class ComputerPeripherals {
    private ComputerPeripherals() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(PeripheralCapability.get(), CDGBlockEntityTypes.CHEMICAL_TURRET.get(), (turret, side) -> new ChemicalTurretPeripheral(turret));
    }
}
