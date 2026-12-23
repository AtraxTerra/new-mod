package dev.ryanhcode.sable.mixin.entity.entities_stick_sublevels;

import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.LivingEntityStickExtension;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.world.entity.InterpolationHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.packet_mixin.PacketActuallyInSubLevelExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Shadow
    private ClientLevel level;

    @WrapOperation(method = "handleEntityPositionSync", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;moveOrInterpolateTo(Lnet/minecraft/world/phys/Vec3;FF)V"))
    private void sable$handlePositionSync(final Entity instance, final Vec3 position, final float yRot, final float xRot, final Operation<Void> original, @Local(argsOnly = true) final ClientboundEntityPositionSyncPacket packet) {
        this.sable$lerp(instance, position, yRot, xRot, ((PacketActuallyInSubLevelExtension) (Object) packet).sable$isActuallyInSubLevel(), original);
    }

    /**
     * Positions in plots are far away from the entity, but only entities that really are in the plot should be moved there.
     */
    @WrapOperation(method = "handleEntityPositionSync", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;snapTo(Lnet/minecraft/world/phys/Vec3;FF)V"))
    private void sable$handlePositionSyncSnap(final Entity instance, final Vec3 position, final float yRot, final float xRot, final Operation<Void> original, @Local(argsOnly = true) final ClientboundEntityPositionSyncPacket packet) {
        final SubLevelContainer container = SubLevelContainer.getContainer(this.level);
        final boolean plotPosition = container != null && container.inBounds(BlockPos.containing(position));

        if (plotPosition || Sable.HELPER.getContaining(this.level, instance.position()) != null || ((EntityStickExtension) instance).sable$getPlotPosition() != null) {
            this.sable$lerp(instance, position, yRot, xRot, ((PacketActuallyInSubLevelExtension) (Object) packet).sable$isActuallyInSubLevel(),
                    args -> {
                        original.call(args);
                        return null;
                    });
            return;
        }

        original.call(instance, position, yRot, xRot);
    }

    @WrapOperation(method = "handleMoveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;moveOrInterpolateTo(Lnet/minecraft/world/phys/Vec3;FF)V"))
    private void sable$handleMoveEntity(final Entity instance, final Vec3 position, final float yRot, final float xRot, final Operation<Void> original, @Local(argsOnly = true) final ClientboundMoveEntityPacket packet) {
        this.sable$lerp(instance, position, yRot, xRot, sable$isActuallyInSubLevel(packet), original);
    }

    @WrapOperation(method = "handleMoveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;moveOrInterpolateTo(Lnet/minecraft/world/phys/Vec3;)V"))
    private void sable$handleMoveEntityPosition(final Entity instance, final Vec3 position, final Operation<Void> original, @Local(argsOnly = true) final ClientboundMoveEntityPacket packet) {
        final InterpolationHandler interpolation = instance.getInterpolation();
        final float yRot = interpolation != null ? interpolation.yRot() : instance.getYRot();
        final float xRot = interpolation != null ? interpolation.xRot() : instance.getXRot();
        this.sable$lerp(instance, position, yRot, xRot, sable$isActuallyInSubLevel(packet), args -> original.call(args[0], args[1]));
    }

    /**
     * Rotations of entities on sub-levels go along with the interpolation in the plot.
     */
    @WrapOperation(method = "handleMoveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;moveOrInterpolateTo(FF)V"))
    private void sable$handleRotateEntity(final Entity instance, final float yRot, final float xRot, final Operation<Void> original) {
        if (instance instanceof final LivingEntityStickExtension extension && extension.sable$getPlotPosition() != null) {
            extension.sable$plotLerpRotationTo(yRot, xRot, InterpolationHandler.DEFAULT_INTERPOLATION_STEPS);
            return;
        }

        original.call(instance, yRot, xRot);
    }

    @Unique
    private static boolean sable$isActuallyInSubLevel(final ClientboundMoveEntityPacket packet) {
        return packet instanceof final PacketActuallyInSubLevelExtension extension && extension.sable$isActuallyInSubLevel();
    }

    @Unique
    private void sable$lerp(final Entity entity, final Vec3 packetPos, final float yRot, final float xRot, final boolean actuallyInSubLevel, final Operation<Void> original) {
        final EntityStickExtension extension = (EntityStickExtension) entity;
        final Vec3 pos = packetPos;

        final SubLevelContainer container = SubLevelContainer.getContainer(this.level);
        final SubLevel subLevel = Sable.HELPER.getContaining(this.level, pos);
        final Vec3 plotPosition = extension.sable$getPlotPosition();

        if (!actuallyInSubLevel && subLevel == null && container.inBounds(BlockPos.containing(pos))) {
            return;
        }

        if (subLevel != null && !actuallyInSubLevel) {
            if (!(entity instanceof LivingEntity)) {
                original.call(entity, subLevel.logicalPose().transformPosition(pos), yRot, xRot);
                return;
            }

            if (plotPosition == null) {
                // just jumped on a sub-level
                extension.sable$setPlotPosition(subLevel.logicalPose().transformPositionInverse(entity.position()));
            } else {
                final SubLevel existingSubLevel = Sable.HELPER.getContaining(this.level, plotPosition);
                if (existingSubLevel != null && subLevel != existingSubLevel) {
                    final Vec3 globalPlotPos = existingSubLevel.logicalPose().transformPosition(plotPosition);
                    extension.sable$setPlotPosition(subLevel.logicalPose().transformPositionInverse(globalPlotPos));
                }
            }

            // The position and the rotation are interpolated in the plot instead
            if (entity.getInterpolation() != null) {
                entity.getInterpolation().cancel();
            }

            ((LivingEntityStickExtension) entity).sable$plotLerpRotationTo(yRot, xRot, InterpolationHandler.DEFAULT_INTERPOLATION_STEPS);
            extension.sable$plotLerpTo(pos, InterpolationHandler.DEFAULT_INTERPOLATION_STEPS);
        } else {
            final SubLevel existingSubLevel = Sable.HELPER.getContaining(this.level, entity.position());

            if (subLevel != null && actuallyInSubLevel && existingSubLevel != subLevel) {
                entity.setPos(subLevel.logicalPose().transformPositionInverse(entity.position()));
            } else if (existingSubLevel != null && subLevel == null) {
                entity.setPos(existingSubLevel.logicalPose().transformPosition(entity.position()));
            }

            original.call(entity, pos, yRot, xRot);
            extension.sable$setPlotPosition(null);
        }
    }
}