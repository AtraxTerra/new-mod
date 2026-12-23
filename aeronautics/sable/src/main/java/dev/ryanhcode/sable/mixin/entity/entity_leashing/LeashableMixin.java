package dev.ryanhcode.sable.mixin.entity.entity_leashing;

import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Leashable.class)
public interface LeashableMixin {

    /**
     * The spring between both ends is computed in global space
     */
    @WrapOperation(method = "computeElasticInteraction", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;position()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 sable$globalPosition(final Entity instance, final Operation<Vec3> original) {
        return Sable.HELPER.projectOutOfSubLevel(instance.level(), original.call(instance));
    }

    @WrapOperation(method = "checkElasticInteractions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void sable$localImpulse(final Entity instance, final Vec3 impulse, final Operation<Void> original) {
        final SubLevel subLevel = Sable.HELPER.getContaining(instance);
        original.call(instance, subLevel == null ? impulse : subLevel.logicalPose().transformNormalInverse(impulse));
    }
}
