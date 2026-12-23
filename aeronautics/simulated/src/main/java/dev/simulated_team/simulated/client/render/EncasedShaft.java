package dev.simulated_team.simulated.client.render;

import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;

/**
 * The first versions of Create Fly for 26.2 have one half shaft for all blocks, later ones have another one for casings
 */
final class EncasedShaft {

    static final PartialModel HALF = find();

    private EncasedShaft() {
    }

    private static PartialModel find() {
        try {
            return AllPartialModels.ENCASED_SHAFT_HALF;
        } catch (final NoSuchFieldError e) {
            return AllPartialModels.SHAFT_HALF;
        }
    }
}
