package dev.ryanhcode.sable.mixin.water_occlusion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.sublevel.water_occlusion.WaterOcclusionContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;


/**
 * Entities in occluded regions do not touch the fluid around them
 */
@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionMixin {

    @WrapOperation(method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockGetter;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState sable$occludeFluid(final BlockGetter instance, final BlockPos pos, final Operation<FluidState> original, @Local(argsOnly = true) final Entity entity) {
        final FluidState state = original.call(instance, pos);

        if (state.isEmpty()) {
            return state;
        }

        final WaterOcclusionContainer<?> container = WaterOcclusionContainer.getContainer(entity.level());

        if (container != null && (container.isOccluded(entity.getBoundingBox().getCenter()) || container.isOccluded(entity.position()))) {
            return Fluids.EMPTY.defaultFluidState();
        }
        return state;
    }
}
