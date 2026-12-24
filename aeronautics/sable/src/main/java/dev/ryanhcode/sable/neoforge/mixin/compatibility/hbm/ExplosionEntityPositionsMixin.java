package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.hbm.PlotView;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The same as {@link EntityPositionsMixin} for the explosions of HBM 1.0.5, which have methods of the same names.
 */
@Pseudo
@Mixin(targets = {
        "com.hbm.explosion.vanillant.standard.ExplosionEntityProcessor",
        "com.hbm.explosion.vanillant.standard.MultiPointExplosionEntityProcessor"
}, remap = false)
public class ExplosionEntityPositionsMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"), require = 0)
    private static double sable$getX(final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).x;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getY()D"), require = 0)
    private static double sable$getY(final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).y;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"), require = 0)
    private static double sable$getZ(final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).z;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getEyeY()D"), require = 0)
    private static double sable$getEyeY(final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).y;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"), require = 0)
    private static AABB sable$getBoundingBox(final Entity entity, final Operation<AABB> original) {
        return original.call(entity).move(PlotView.offset(entity));
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(Lnet/minecraft/world/phys/Vec3;)V"), require = 0)
    private static void sable$push(final Entity entity, final Vec3 movement, final Operation<Void> original) {
        original.call(entity, PlotView.toLevel(entity, movement));
    }
}
