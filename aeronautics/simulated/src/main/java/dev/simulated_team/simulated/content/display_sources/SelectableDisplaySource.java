package dev.simulated_team.simulated.content.display_sources;

import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * A display source that lets the player choose what to show
 */
public interface SelectableDisplaySource {

    int getWidth();

    /**
     * Client only
     */
    List<Component> getOptions();

    /**
     * The name of the chosen index in the config of the display link
     */
    String getSelectionKey();
}
