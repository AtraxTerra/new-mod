package com.aesefficio.interiors.foundation.mixin;

import com.aesefficio.interiors.content.block.chair.BigChairBlock;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.contraptions.Contraption;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

@Mixin(AbstractContraptionEntity.class)
public abstract class AbstractContraptionEntityMixin {
	@Shadow
	protected Contraption contraption;

	@ModifyReturnValue(method = "getPassengerPosition(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"))
	private @Nullable Vec3 interiors$raisePassengerOfBigChair(@Nullable Vec3 position, Entity passenger, float partialTicks) {
		if(position == null || contraption == null) return position;
		BlockPos seat = contraption.getSeatOf(passenger.getUUID());
		if(seat == null) return position;
		StructureBlockInfo block = contraption.getBlocks().get(seat);
		return block != null && block.state().getBlock() instanceof BigChairBlock ? position.add(0, BigChairBlock.RAISED_BY, 0) : position;
	}
}
