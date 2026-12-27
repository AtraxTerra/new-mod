package com.hlysine.create_connected.content.fluidvessel;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.registries.CCBlockEntityTypes;
import com.zurrtum.create.infrastructure.fluids.FluidInventory;
import com.zurrtum.create.infrastructure.transfer.FluidInventoryStorage;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Shows the content of vessels to the pipes and machines of other mods. Create's own blocks ask the block instead, see
 * {@link FluidVesselBlock#getFluidInventory}.
 */
@EventBusSubscriber(modid = CreateConnected.MODID)
public final class VesselFluidCapability {

    private VesselFluidCapability() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, CCBlockEntityTypes.FLUID_VESSEL.get(),
                (vessel, side) -> FluidInventoryStorage.of(inventoryOf(vessel), side));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, CCBlockEntityTypes.CREATIVE_FLUID_VESSEL.get(),
                (vessel, side) -> FluidInventoryStorage.of(inventoryOf(vessel), side));
    }

    static FluidInventory inventoryOf(FluidVesselBlockEntity vessel) {
        if (vessel.fluidCapability == null)
            vessel.refreshCapability();
        return vessel.fluidCapability;
    }

    /**
     * The part of a vessel changes tank when the vessel grows or shrinks, or becomes a boiler.
     */
    static void invalidate(FluidVesselBlockEntity vessel) {
        if (vessel.hasLevel())
            vessel.invalidateCapabilities();
    }
}
