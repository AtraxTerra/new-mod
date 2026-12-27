package com.aesefficio.interiors.content.registry;

import com.aesefficio.interiors.CreateInteriors;
import com.aesefficio.interiors.content.entity.BigSeatEntity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CIEntities {
	private static final DeferredRegister.Entities REGISTER = DeferredRegister.createEntities(CreateInteriors.ID);

	/**
	 * As large as Create's seat entity: a taller one would also be found in the block below, and make its seat an occupied one.
	 */
	public static final DeferredHolder<EntityType<?>, EntityType<BigSeatEntity>> BIG_SEAT = REGISTER.registerEntityType(
			"big_seat", BigSeatEntity::new, MobCategory.MISC, builder -> builder
					.fireImmune()
					.sized(0.25f, 0.35f)
					.clientTrackingRange(5)
					.updateInterval(Integer.MAX_VALUE)
					.setShouldReceiveVelocityUpdates(false));

	public static void register(IEventBus modBus) {
		REGISTER.register(modBus);
	}
}
