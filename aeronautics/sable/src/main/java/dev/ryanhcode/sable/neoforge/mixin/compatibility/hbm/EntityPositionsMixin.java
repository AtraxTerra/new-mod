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
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Everything which compares the position of an entity with the one of a machine.
 */
@Pseudo
@Mixin(targets = {
        // HBM 1.0.5, HBM Space 1.0.2
        "com.hbm.blockentity.GlyphidSpawnerBlockEntity",
        "com.hbm.blockentity.StatueElbFBlockEntity",
        "com.hbm.blockentity.bomb.CrashedBombBlockEntity",
        "com.hbm.blockentity.machine.AutosawBlockEntity",
        "com.hbm.blockentity.machine.BroadcasterBlockEntity",
        "com.hbm.blockentity.machine.CargoElevatorBlockEntity",
        "com.hbm.blockentity.machine.DemonLampBlockEntity",
        "com.hbm.blockentity.machine.FanBlockEntity",
        "com.hbm.blockentity.machine.OreSlopperBlockEntity",
        "com.hbm.blockentity.machine.RepulsionFieldBlockEntity",
        "com.hbm.blockentity.machine.TeslaDischarge",
        "com.hbm.blockentity.machine.ThresherBlockEntity",
        "com.hbm.blockentity.machine.TurbofanBlockEntity",
        "com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity",
        "com.hbm.blockentity.machine.oil.GasFlareBlockEntity",
        "com.hbm.blockentity.machine.pile.PileRay",
        "com.hbm.blockentity.machine.storage.BatterySocketDischarge",
        "com.hbm.blockentity.machine.thermal.TimberSawBlockEntity",
        "com.hbm.explosion.ExplosionThermo",
        "com.hbm.explosion.NuclearShockwave",
        "com.hbmspace.blockentity.deco.GeysirDCMBlockEntity",
        "com.hbmspace.blockentity.deco.LightningVolcanoBlockEntity",
        "com.hbmspace.blockentity.machine.DysonReceiverBlockEntity",
        // Both
        "com.hbm.explosion.ExplosionChaos",
        "com.hbm.explosion.ExplosionHurtUtil",
        "com.hbm.util.ContaminationUtil",
        "com.hbmspace.hazard.NeutronExposureSpace",
        // HBM 1.0.3, HBM Space 1.0.0
        "com.hbm.blockentity.BlockEntityGlyphidSpawner",
        "com.hbm.blockentity.BlockEntityStatueElbF",
        "com.hbm.blockentity.bomb.BlockEntityCrashedBomb",
        "com.hbm.blockentity.machine.BlockEntityBroadcaster",
        "com.hbm.blockentity.machine.BlockEntityCargoElevator",
        "com.hbm.blockentity.machine.BlockEntityCore",
        "com.hbm.blockentity.machine.BlockEntityDemonLamp",
        "com.hbm.blockentity.machine.BlockEntityFan",
        "com.hbm.blockentity.machine.BlockEntityForceField",
        "com.hbm.blockentity.machine.BlockEntityMachineAutosaw",
        "com.hbm.blockentity.machine.BlockEntityMachineOreSlopper",
        "com.hbm.blockentity.machine.BlockEntityMachineTurbofan",
        "com.hbm.blockentity.machine.BlockEntitySawmill",
        "com.hbm.blockentity.machine.BlockEntityTesla",
        "com.hbm.blockentity.machine.BlockEntityThresher",
        "com.hbm.blockentity.machine.storage.BlockEntityBatterySocket",
        "com.hbm.explosion.ExplosionNukeGeneric",
        "com.hbm.explosion.vanillant.standard.EntityProcessorCross",
        "com.hbm.explosion.vanillant.standard.EntityProcessorStandard",
        "com.hbmspace.blockentity.deco.BlockEntityGeysirDCM",
        "com.hbmspace.blockentity.deco.BlockEntityLightningVolcano",
        "com.hbmspace.blockentity.machine.BlockEntityDysonReceiver"
}, remap = false)
public class EntityPositionsMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "getX()D"), require = 0)
    private static double sable$getX(@Coerce final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).x;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "getY()D"), require = 0)
    private static double sable$getY(@Coerce final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).y;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "getZ()D"), require = 0)
    private static double sable$getZ(@Coerce final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).z;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "getEyeY()D"), require = 0)
    private static double sable$getEyeY(@Coerce final Entity entity, final Operation<Double> original) {
        return original.call(entity) + PlotView.offset(entity).y;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "position()Lnet/minecraft/world/phys/Vec3;"), require = 0)
    private static Vec3 sable$position(@Coerce final Entity entity, final Operation<Vec3> original) {
        return PlotView.position(entity, original.call(entity));
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "getEyePosition()Lnet/minecraft/world/phys/Vec3;"), require = 0)
    private static Vec3 sable$getEyePosition(@Coerce final Entity entity, final Operation<Vec3> original) {
        return PlotView.position(entity, original.call(entity));
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "getBoundingBox()Lnet/minecraft/world/phys/AABB;"), require = 0)
    private static AABB sable$getBoundingBox(@Coerce final Entity entity, final Operation<AABB> original) {
        return original.call(entity).move(PlotView.offset(entity));
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "getDeltaMovement()Lnet/minecraft/world/phys/Vec3;"), require = 0)
    private static Vec3 sable$getDeltaMovement(@Coerce final Entity entity, final Operation<Vec3> original) {
        return PlotView.toPlot(entity, original.call(entity));
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"), require = 0)
    private static void sable$setDeltaMovement(@Coerce final Entity entity, final Vec3 movement, final Operation<Void> original) {
        original.call(entity, PlotView.toLevel(entity, movement));
    }

    @WrapOperation(method = "*", at = {
            @At(value = "INVOKE", target = "setDeltaMovement(DDD)V"),
            @At(value = "INVOKE", target = "push(DDD)V")
    }, require = 0)
    private static void sable$move(@Coerce final Entity entity, final double x, final double y, final double z, final Operation<Void> original) {
        final Vec3 movement = PlotView.toLevel(entity, new Vec3(x, y, z));
        original.call(entity, movement.x, movement.y, movement.z);
    }
}
