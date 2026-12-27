package com.aesefficio.interiors.foundation.mixin;

import com.aesefficio.interiors.content.block.chair.BigChairBlock;
import com.aesefficio.interiors.content.entity.BigSeatEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.contraptions.actors.seat.SeatBlock;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Makes entities sit higher on the big chairs, wherever the call to sit down comes from.
 */
@Mixin(SeatBlock.class)
public abstract class SeatBlockMixin {
	@ModifyExpressionValue(method = "sitDown(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/Level;)Lcom/zurrtum/create/content/contraptions/actors/seat/SeatEntity;"))
	private static SeatEntity interiors$createCorrectSeatEntity(SeatEntity original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
		return interiors$isBigChair(level, pos) ? new BigSeatEntity(level) : original;
	}

	@ModifyArg(method = "sitDown(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/contraptions/actors/seat/SeatEntity;setPos(DDD)V"), index = 1)
	private static double interiors$raiseSeatEntity(double y, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
		return interiors$isBigChair(level, pos) ? y + BigChairBlock.RAISED_BY : y;
	}

	@Unique
	private static boolean interiors$isBigChair(Level level, BlockPos pos) {
		return level.getBlockState(pos).getBlock() instanceof BigChairBlock;
	}
}
