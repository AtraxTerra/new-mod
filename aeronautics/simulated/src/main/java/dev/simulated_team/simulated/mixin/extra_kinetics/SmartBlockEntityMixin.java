package dev.simulated_team.simulated.mixin.extra_kinetics;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.api.registry.SimpleRegistry;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import dev.simulated_team.simulated.util.extra_kinetics.ExtraKinetics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Extra kinetics share the type of the block entity they are in, but the behaviours added for the type are only for the
 * latter
 */
@Mixin(SmartBlockEntity.class)
public class SmartBlockEntityMixin {

    @WrapOperation(method = "initialize()V", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/api/registry/SimpleRegistry$Multi;get(Ljava/lang/Object;)Ljava/util/List;"))
    private List<?> simulated$skipForExtraKinetics(final SimpleRegistry.Multi<?, ?> instance, final Object type, final Operation<List<?>> original) {
        return this instanceof ExtraKinetics.ExtraKineticsBlockEntity ? List.of() : original.call(instance, type);
    }
}
