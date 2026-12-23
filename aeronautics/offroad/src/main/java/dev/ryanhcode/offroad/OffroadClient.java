package dev.ryanhcode.offroad;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import dev.ryanhcode.offroad.index.OffroadBlockEntityTypes;
import dev.ryanhcode.offroad.index.OffroadBlocks;
import dev.ryanhcode.offroad.content.blocks.rock_cutting_wheel.RockCuttingWheelMovementRender;
import dev.ryanhcode.offroad.client.SuspensionStrengthScrollBehaviour;
import dev.ryanhcode.offroad.content.ponder.OffroadPonderPlugin;
import dev.ryanhcode.offroad.index.OffroadPartialModels;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;

public class OffroadClient {
	public static void init() {
		PonderIndex.addPlugin(new OffroadPonderPlugin());

		OffroadPartialModels.init();
	}

	/**
	 * What needs the registered objects
	 */
	public static void setup() {
		BlockEntityBehaviour.addClient(OffroadBlockEntityTypes.WHEEL_MOUNT.get(), SuspensionStrengthScrollBehaviour::new);
		MovementBehaviour.REGISTRY.get(OffroadBlocks.ROCK_CUTTER_BLOCK.get()).attachRender = new RockCuttingWheelMovementRender();
	}
}
