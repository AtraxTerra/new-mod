package com.hlysine.create_connected.client;

import com.hlysine.create_connected.client.redstone.LinkedThrottleLeverRenderer;
import com.hlysine.create_connected.client.redstone.LinkedTransmitterFrequencySlot;
import com.hlysine.create_connected.compat.SimCompatRegistry;
import com.zurrtum.create.client.AllBlockEntityBehaviours;
import com.zurrtum.create.client.AllBlockEntityRenders;
import dev.simulated_team.simulated.content.blocks.throttle_lever.ThrottleLeverVisual;

/**
 * Only loaded when Create Simulated is there.
 */
final class SimCompatClient {

    private SimCompatClient() {
    }

    static void register() {
        AllBlockEntityRenders.normal(SimCompatRegistry.LINKED_THROTTLE_LEVER_ENTITY.get(), LinkedThrottleLeverRenderer::new, ThrottleLeverVisual::new);
        AllBlockEntityBehaviours.add(SimCompatRegistry.LINKED_THROTTLE_LEVER_ENTITY.get(), LinkedTransmitterFrequencySlot::createLink);
    }
}
