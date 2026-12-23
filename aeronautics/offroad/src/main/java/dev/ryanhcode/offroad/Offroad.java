package dev.ryanhcode.offroad;

import java.util.function.Supplier;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipHelper;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.util.SimColors;
import dev.ryanhcode.offroad.data.OffroadLang;
import dev.ryanhcode.offroad.events.OffroadCommonEvents;
import dev.ryanhcode.offroad.index.*;
import dev.ryanhcode.offroad.network.OffroadPacketManager;
import dev.ryanhcode.sable.platform.SableEventPlatform;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Offroad {
	public static final String MOD_ID = "offroad";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Supplier<SimulatedRegistrate> REGISTRATE = Suppliers.memoize(() ->
			new SimulatedRegistrate(Offroad.path(MOD_ID), MOD_ID));

	public static void init() {
		setTooltips();

		OffroadBlocks.init();
		OffroadBlockEntityTypes.init();
		OffroadEntityTypes.init();
		OffroadDataComponents.init();
		OffroadItems.init();
		OffroadSoundEvents.init();
		OffroadPacketManager.init();

		OffroadContraptionTypes.init();

		listenCommonEvents();
	}

	public static void setTooltips() {
		getRegistrate().setTooltipModifierFactory(item -> {
			final Rarity rarity = item.getDefaultInstance().getRarity();
			FontHelper.Palette color = FontHelper.Palette.STANDARD_CREATE;
			if (rarity == Rarity.EPIC)
				color = new FontHelper.Palette(TooltipHelper.styleFromColor(SimColors.EPIC_OURPLE), TooltipHelper.styleFromColor(rarity.color()));

			return new ItemDescription
					.Modifier(item, color)
					.andThen(TooltipModifier.mapNull(KineticStats.create(item)));
		});
	}

	private static void listenCommonEvents() {
		SableEventPlatform.INSTANCE.onPhysicsTick(OffroadCommonEvents::physicsTick);
	}

	public static SimulatedRegistrate getRegistrate() {
		return REGISTRATE.get();
	}

	public static Identifier path(final String path) {
		return Identifier.tryBuild(MOD_ID, path);
	}
}
