package dev.eriksonn.aeronautics;

import com.zurrtum.create.api.registry.CreateRegistryKeys;
import dev.eriksonn.aeronautics.client.behaviour.AeroBlockEntityBehaviours;
import dev.simulated_team.simulated.client.behaviour.SelectableDisplaySourceRender;
import dev.eriksonn.aeronautics.content.ponder.AeroPonderPlugin;
import dev.eriksonn.aeronautics.index.AeroClickInteractions;
import dev.eriksonn.aeronautics.index.AeroPartialModels;
import dev.eriksonn.aeronautics.index.client.AeroClientRegistries;
import dev.eriksonn.aeronautics.index.client.AeroSituationalMusic;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;

public class AeronauticsClient {
    public static void init() {
        PonderIndex.addPlugin(new AeroPonderPlugin());

        AeroClientRegistries.init();
        AeroPartialModels.init();
        AeroSituationalMusic.init();
        AeroClickInteractions.init();

    }

    /**
     * Called once everything is registered
     */
    public static void setup() {
        AeroBlockEntityBehaviours.register();
        Aeronautics.getRegistrate().getAll(CreateRegistryKeys.DISPLAY_SOURCE).forEach(source -> SelectableDisplaySourceRender.attach(source.get()));
    }
}
