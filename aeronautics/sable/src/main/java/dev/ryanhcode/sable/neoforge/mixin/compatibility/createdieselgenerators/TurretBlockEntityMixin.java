package dev.ryanhcode.sable.neoforge.mixin.compatibility.createdieselgenerators;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The turret aims with the position of its block. On a sub-level the targets are brought to its plot, so that
 * everything, the shot and the model included, stays relative to the sub-level.
 */
@Pseudo
@Mixin(targets = "com.jesz.createdieselgenerators.content.turret.TurretBlockEntity", remap = false)
public class TurretBlockEntityMixin {

    @Shadow
    public Player controllingPlayer;

    @Unique
    private SubLevel sable$subLevel() {
        final BlockEntity self = (BlockEntity) (Object) this;
        return self.getLevel() == null ? null : Sable.HELPER.getContaining(self.getLevel(), self.getBlockPos());
    }

    @Unique
    private Vec3 sable$toPlot(final Entity entity, final Vec3 position) {
        final SubLevel subLevel = this.sable$subLevel();

        if (subLevel == null || Sable.HELPER.getContaining(entity.level(), position) == subLevel) {
            return position;
        }
        return subLevel.logicalPose().transformPositionInverse(position);
    }

    @WrapOperation(method = {"tick", "lambda$updateTargetedEntity$1"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 sable$targetPosition(final Entity entity, final Operation<Vec3> original) {
        return this.sable$toPlot(entity, original.call(entity));
    }

    @WrapOperation(method = "isValidTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 sable$candidatePosition(final LivingEntity entity, final Operation<Vec3> original) {
        return this.sable$toPlot(entity, original.call(entity));
    }

    /**
     * The gunner looks where the turret does
     */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setYHeadRot(F)V"))
    private void sable$turnGunner(final LivingEntity gunner, final float yaw, final Operation<Void> original) {
        final SubLevel subLevel = this.sable$subLevel();
        original.call(gunner, subLevel == null ? yaw : sable$yaw(subLevel.logicalPose().transformNormal(Vec3.directionFromRotation(0, yaw))));
    }

    /**
     * The turret looks where the player does
     */
    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;yHeadRotO:F"))
    private float sable$playerYaw(final float yaw) {
        final Vec3 look = this.sable$playerLook();
        return look == null ? yaw : sable$yaw(look);
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;xRotO:F"))
    private float sable$playerPitch(final float pitch) {
        final Vec3 look = this.sable$playerLook();
        return look == null ? pitch : (float) -Math.toDegrees(Math.asin(Mth.clamp(look.y, -1, 1)));
    }

    @Unique
    private Vec3 sable$playerLook() {
        final SubLevel subLevel = this.sable$subLevel();
        return subLevel == null ? null : subLevel.logicalPose().transformNormalInverse(Vec3.directionFromRotation(this.controllingPlayer.xRotO, this.controllingPlayer.yHeadRotO));
    }

    @Unique
    private static float sable$yaw(final Vec3 direction) {
        return (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
    }
}
