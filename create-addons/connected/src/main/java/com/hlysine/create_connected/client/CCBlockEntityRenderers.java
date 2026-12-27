package com.hlysine.create_connected.client;

import com.hlysine.create_connected.client.dashboard.DashboardRenderer;
import com.hlysine.create_connected.client.fluidvessel.FluidVesselRenderer;
import com.hlysine.create_connected.client.kinetics.ChainCogwheelRenderer;
import com.hlysine.create_connected.client.kinetics.ChainCogwheelVisual;
import com.hlysine.create_connected.client.kinetics.CrankWheelRenderer;
import com.hlysine.create_connected.client.kinetics.CrankWheelVisual;
import com.hlysine.create_connected.client.kinetics.KineticBridgeRenderer;
import com.hlysine.create_connected.client.kinetics.KineticBridgeVisual;
import com.hlysine.create_connected.client.kinetics.ShaftHalvesRenderer;
import com.hlysine.create_connected.client.kinetics.ShaftHalvesVisual;
import com.hlysine.create_connected.client.redstone.LinkedAnalogLeverRenderer;
import com.hlysine.create_connected.registrate.BlockEntityEntry;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.zurrtum.create.client.content.logistics.chute.ChuteRenderer;
import com.zurrtum.create.client.content.redstone.analogLever.AnalogLeverVisual;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;

import static com.hlysine.create_connected.registries.CCBlockEntityTypes.*;
import static com.zurrtum.create.client.AllBlockEntityRenders.normal;
import static com.zurrtum.create.client.AllBlockEntityRenders.render;
import static com.zurrtum.create.client.AllBlockEntityRenders.visual;

/**
 * How block entities are drawn, with and without Flywheel.
 */
public final class CCBlockEntityRenderers {

    private CCBlockEntityRenderers() {
    }

    public static void register() {
        visual(ENCASED_CHAIN_COGWHEEL.get(), ChainCogwheelRenderer::new, ChainCogwheelVisual::new);
        visual(CRANK_WHEEL.get(), CrankWheelRenderer::new, CrankWheelVisual::new);

        shaftHalves(PARALLEL_GEARBOX);
        shaftHalves(SIX_WAY_GEARBOX);
        shaftHalves(BRASS_GEARBOX);
        shaftHalves(OVERSTRESS_CLUTCH);
        shaftHalves(INVERTED_CLUTCH);
        shaftHalves(INVERTED_GEARSHIFT);
        shaftHalves(CENTRIFUGAL_CLUTCH);
        shaftHalves(FREEWHEEL_CLUTCH);
        shaftHalves(BRAKE);
        shaftHalves(KINETIC_BATTERY);

        visual(SHEAR_PIN.get(), BracketedKineticBlockEntityRenderer::new, SingleAxisRotatingVisual.of(CCPartialModels.SHEAR_PIN));
        visual(KINETIC_BRIDGE.get(), KineticBridgeRenderer::source, KineticBridgeVisual.factory(false));
        visual(KINETIC_BRIDGE_DESTINATION.get(), KineticBridgeRenderer::destination, KineticBridgeVisual.factory(true));

        render(FLUID_VESSEL.get(), FluidVesselRenderer::new);
        render(CREATIVE_FLUID_VESSEL.get(), FluidVesselRenderer::new);
        render(INVENTORY_BRIDGE.get(), SmartBlockEntityRenderer::new);
        render(BRASS_CHUTE.get(), ChuteRenderer::new);
        render(DASHBOARD.get(), DashboardRenderer::new);
        render(LINKED_TRANSMITTER.get(), SmartBlockEntityRenderer::new);
        normal(LINKED_ANALOG_LEVER.get(), LinkedAnalogLeverRenderer::new, AnalogLeverVisual::new);
    }

    private static <T extends KineticBlockEntity> void shaftHalves(BlockEntityEntry<T> type) {
        visual(type.get(), ShaftHalvesRenderer<T>::new, ShaftHalvesVisual<T>::new);
    }
}
