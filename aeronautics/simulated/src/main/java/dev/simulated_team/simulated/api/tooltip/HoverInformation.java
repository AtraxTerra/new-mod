package dev.simulated_team.simulated.api.tooltip;

import dev.simulated_team.simulated.client.behaviour.KineticTooltips;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * A block entity that shows something to every player who looks at it
 */
public interface HoverInformation {

    /**
     * Only called on the client
     *
     * @return whether anything was added
     */
    default boolean addToTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
        return KineticTooltips.hover(this, tooltip, isPlayerSneaking);
    }
}
