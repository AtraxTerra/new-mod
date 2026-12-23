package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.airflow;

import net.minecraft.world.phys.Vec3;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zurrtum.create.content.kinetics.fan.processing.FanProcessingType;
import dev.ryanhcode.sable.ActiveSableCompanion;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FanProcessingType.class)
public interface FanProcessingTypeMixin {
	@WrapMethod(method = "getAt")
	private static FanProcessingType getAt(Level level, BlockPos pos, Operation<FanProcessingType> original) {
		ActiveSableCompanion helper = Sable.HELPER;
		return helper.runIncludingSubLevels(level, Vec3.atCenterOf(pos), true, helper.getContaining(level, pos),
				(subLevel, relativePos) -> original.call(level, relativePos));
	}
}
