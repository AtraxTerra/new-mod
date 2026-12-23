package dev.simulated_team.simulated.api.tooltip;

import dev.simulated_team.simulated.client.behaviour.KineticTooltips;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * A block entity that shows something to players who wear goggles. Create only looks at client side behaviours for
 * this, {@link dev.simulated_team.simulated.client.behaviour.BlockEntityTooltipBehaviour} asks the block entity.
 */
public interface GoggleInformation {

    /**
     * Only called on the client
     *
     * @return whether anything was added
     */
    default boolean addToGoggleTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
        return KineticTooltips.goggles(this, tooltip, isPlayerSneaking);
    }
}
