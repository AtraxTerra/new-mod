package com.hlysine.create_connected.client;

import com.hlysine.create_connected.ConnectedLang;
import com.hlysine.create_connected.client.behaviour.ClutchValueBox;
import com.hlysine.create_connected.client.behaviour.ConnectedScrollBehaviours;
import com.hlysine.create_connected.client.behaviour.CrankWheelAudioBehaviour;
import com.hlysine.create_connected.client.behaviour.FluidVesselTooltipBehaviour;
import com.hlysine.create_connected.client.behaviour.InventoryBridgeFilterSlot;
import com.hlysine.create_connected.client.behaviour.KineticBatteryTooltipBehaviour;
import com.hlysine.create_connected.client.behaviour.KineticBatteryValueBox;
import com.hlysine.create_connected.client.behaviour.OverstressClutchTooltipBehaviour;
import com.hlysine.create_connected.client.redstone.LinkedTransmitterFrequencySlot;
import com.hlysine.create_connected.registrate.BlockEntityEntry;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.RotationDirectionScrollBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.AnalogLeverTooltipBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.ChuteTooltipBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.GeneratingKineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;

import static com.hlysine.create_connected.registries.CCBlockEntityTypes.*;
import static com.zurrtum.create.client.AllBlockEntityBehaviours.add;

/**
 * The client's part of block entities: tooltips, sounds, and the boxes in which values are set.
 */
public final class CCBlockEntityBehaviours {

    private CCBlockEntityBehaviours() {
    }

    public static void register() {
        kinetic(ENCASED_CHAIN_COGWHEEL);
        kinetic(PARALLEL_GEARBOX);
        kinetic(SIX_WAY_GEARBOX);
        kinetic(BRASS_GEARBOX);
        kinetic(INVERTED_CLUTCH);
        kinetic(INVERTED_GEARSHIFT);
        kinetic(CENTRIFUGAL_CLUTCH);
        kinetic(FREEWHEEL_CLUTCH);
        kinetic(BRAKE);
        kinetic(SHEAR_PIN);
        kinetic(KINETIC_BRIDGE);

        add(CRANK_WHEEL.get(), GeneratingKineticTooltipBehaviour::new, CrankWheelAudioBehaviour::new);
        add(OVERSTRESS_CLUTCH.get(), OverstressClutchTooltipBehaviour::new, KineticAudioBehaviour::new, ConnectedScrollBehaviours::overstressClutch);
        add(KINETIC_BRIDGE_DESTINATION.get(), GeneratingKineticTooltipBehaviour::new, KineticAudioBehaviour::new);
        add(KINETIC_BATTERY.get(), KineticBatteryTooltipBehaviour::new, KineticAudioBehaviour::new,
                be -> new RotationDirectionScrollBehaviour(be, ConnectedLang.translateDirect("battery.rotation_direction"), new KineticBatteryValueBox(3)));

        add(CENTRIFUGAL_CLUTCH.get(), ConnectedScrollBehaviours::centrifugalClutch);
        add(FREEWHEEL_CLUTCH.get(),
                be -> new RotationDirectionScrollBehaviour(be, CreateLang.translateDirect("contraptions.windmill.rotation_direction"), new ClutchValueBox()));
        add(KINETIC_BRIDGE.get(), ConnectedScrollBehaviours::kineticBridge);

        // nothing for the creative vessel, whose content is endless
        add(FLUID_VESSEL.get(), FluidVesselTooltipBehaviour::new);
        add(BRASS_CHUTE.get(), ChuteTooltipBehaviour::new);
        add(INVENTORY_BRIDGE.get(), be -> new SidedFilteringBehaviour(be, new InventoryBridgeFilterSlot()));

        add(LINKED_TRANSMITTER.get(), LinkedTransmitterFrequencySlot::createLink);
        add(LINKED_ANALOG_LEVER.get(), LinkedTransmitterFrequencySlot::createLink, AnalogLeverTooltipBehaviour::new);
    }

    private static <T extends KineticBlockEntity> void kinetic(BlockEntityEntry<T> type) {
        add(type.get(), KineticTooltipBehaviour::new, KineticAudioBehaviour::new);
    }
}
