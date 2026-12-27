package dev.qwxon.tracks;

import com.google.common.base.Suppliers;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import dev.qwxon.tracks.events.TracksCommonEvents;
import dev.qwxon.tracks.index.TracksBlockEntityTypes;
import dev.qwxon.tracks.index.TracksBlocks;
import dev.qwxon.tracks.index.TracksItems;
import dev.ryanhcode.sable.platform.SableEventPlatform;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

public class Tracks {
    public static final String MOD_ID = "tracks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Supplier<SimulatedRegistrate> REGISTRATE = Suppliers.memoize(() -> new SimulatedRegistrate(path(MOD_ID), MOD_ID));

    public static void init() {
        setTooltips();
        TracksBlocks.init();
        TracksBlockEntityTypes.init();
        TracksItems.init();
        SableEventPlatform.INSTANCE.onPhysicsTick(TracksCommonEvents::physicsTick);
    }

    private static void setTooltips() {
        getRegistrate().setTooltipModifierFactory(item -> new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                .andThen(TooltipModifier.mapNull(KineticStats.create(item))));
    }

    public static SimulatedRegistrate getRegistrate() {
        return REGISTRATE.get();
    }

    public static Identifier path(final String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
