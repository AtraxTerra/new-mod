package com.aesefficio.interiors.content.entity;

import com.aesefficio.interiors.content.registry.CIEntities;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What one rides on a big chair. It stands higher in the block than Create's seat entity,
 * see {@link com.aesefficio.interiors.foundation.mixin.SeatBlockMixin}.
 */
public class BigSeatEntity extends SeatEntity {
	public BigSeatEntity(EntityType<? extends BigSeatEntity> type, Level world) {
		super(type, world);
	}

	public BigSeatEntity(Level world) {
		this(CIEntities.BIG_SEAT.get(), world);
		noPhysics = true;
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity entity) {
		return super.getDismountLocationForPassenger(entity).add(0, 0.34f, 0);
	}
}
