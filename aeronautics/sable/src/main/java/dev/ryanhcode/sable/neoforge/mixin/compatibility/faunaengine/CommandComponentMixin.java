package dev.ryanhcode.sable.neoforge.mixin.compatibility.faunaengine;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * A creature that is set free on a sub-level stays around that place of the sub-level.
 */
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.chassis.component.CommandComponent", remap = false)
public class CommandComponentMixin {

    @WrapOperation(method = "applyCommand(Lnet/magister/liberanimalium/chassis/component/command/Stance;Lnet/magister/liberanimalium/chassis/component/command/Modifier;Z)V", at = @At(value = "INVOKE", target = "Lnet/magister/liberanimalium/chassis/FaunaBase;blockPosition()Lnet/minecraft/core/BlockPos;"))
    private BlockPos sable$homeOnSubLevel(@Coerce final Entity body, final Operation<BlockPos> original) {
        final SubLevel subLevel = Sable.HELPER.getTrackingSubLevel(body);
        return subLevel == null ? original.call(body) : BlockPos.containing(subLevel.logicalPose().transformPositionInverse(body.position()));
    }
}
