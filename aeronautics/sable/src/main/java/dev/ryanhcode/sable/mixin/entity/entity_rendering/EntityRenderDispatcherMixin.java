package dev.ryanhcode.sable.mixin.entity.entity_rendering;

import dev.ryanhcode.sable.mixinhelpers.camera.camera_rotation.EntitySubLevelRotationHelper;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.mixinhelpers.entity.entity_rendering.shadows.SubLevelEntityShadowRenderer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.EntityRenderTransform;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderTransforms;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Places entities where their sub-level is drawn, and rotates them to match its rotation.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Shadow
    public @Nullable Camera camera;

    @ModifyReturnValue(method = "extractEntity", at = @At("RETURN"))
    private EntityRenderState sable$extractTransform(final EntityRenderState state, @Local(argsOnly = true) final Entity entity, @Local(argsOnly = true) final float partialTick) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(entity);

        state.setRenderData(EntityRenderTransform.SUB_LEVEL_ORIENTATION, null);
        state.setRenderData(EntityRenderTransform.ROTATION, null);
        state.setRenderData(EntityRenderTransform.SHADOWS, null);

        if (subLevel != null) {
            final Pose3dc pose = subLevel.renderPose(partialTick);
            final Vector3d position = pose.transformPosition(new Vector3d(state.x, state.y, state.z));

            state.x = position.x;
            state.y = position.y;
            state.z = position.z;
            state.setRenderData(EntityRenderTransform.SUB_LEVEL_ORIENTATION, new Quaternionf(pose.orientation()));
        }

        if (EntitySubLevelUtil.shouldKick(entity)) {
            final Quaterniond orientation = EntitySubLevelRotationHelper.getEntityOrientation(entity, x -> ((ClientSubLevel) x).renderPose(), partialTick, EntitySubLevelRotationHelper.Type.ENTITY);

            if (orientation != null) {
                state.setRenderData(EntityRenderTransform.ROTATION, new EntityRenderTransform.Rotation(
                        new Quaternionf(orientation),
                        Sable.HELPER.getEyePositionInterpolated(entity, partialTick).subtract(state.x, state.y, state.z),
                        entity.getEyePosition().subtract(entity.position())));
            }
        }

        if (state.shadowRadius > 0.0f) {
            state.setRenderData(EntityRenderTransform.SHADOWS, SubLevelEntityShadowRenderer.extractShadows(entity, state, partialTick));
        }
        return state;
    }

    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private void sable$rotateEntity(final EntityRenderer<?, ?> instance, final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera, final Operation<Void> original) {
        final EntityRenderTransform.Rotation rotation = state.getRenderData(EntityRenderTransform.ROTATION);

        if (rotation == null) {
            original.call(instance, state, poseStack, collector, camera);
            return;
        }

        poseStack.pushPose();
        sable$rotate(poseStack, rotation);
        original.call(instance, state, poseStack, collector, SubLevelRenderTransforms.localCamera(camera, camera.pos, new Quaterniond(rotation.orientation())));
        poseStack.popPose();
    }

    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitFlame(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lorg/joml/Quaternionf;)V"))
    private void sable$rotateFlame(final SubmitNodeCollector instance, final PoseStack poseStack, final EntityRenderState state, final Quaternionf cameraRotation, final Operation<Void> original) {
        final EntityRenderTransform.Rotation rotation = state.getRenderData(EntityRenderTransform.ROTATION);

        if (rotation == null) {
            original.call(instance, poseStack, state, cameraRotation);
            return;
        }

        poseStack.pushPose();
        sable$rotate(poseStack, rotation);
        original.call(instance, poseStack, state, cameraRotation);
        poseStack.popPose();
    }

    @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void sable$submitShadows(final CallbackInfo ci, @Local(argsOnly = true) final EntityRenderState state, @Local(argsOnly = true) final PoseStack poseStack, @Local(argsOnly = true) final SubmitNodeCollector collector) {
        SubLevelEntityShadowRenderer.submit(state.getRenderData(EntityRenderTransform.SHADOWS), poseStack, collector);
    }

    @Inject(method = "distanceToSqr", at = @At("HEAD"), cancellable = true)
    private void sable$distanceToSqr(final Entity entity, final CallbackInfoReturnable<Double> cir) {
        final Vec3 position = this.camera.position();
        final Vec3 entityPosition = entity.position();
        cir.setReturnValue(Sable.HELPER.distanceSquaredWithSubLevels(entity.level(), position, entityPosition.x, entityPosition.y, entityPosition.z));
    }

    @Unique
    private static void sable$rotate(final PoseStack poseStack, final EntityRenderTransform.Rotation rotation) {
        poseStack.translate(rotation.eye().x, rotation.eye().y, rotation.eye().z);
        poseStack.mulPose(rotation.orientation());
        poseStack.translate(-rotation.eyeOffset().x, -rotation.eyeOffset().y, -rotation.eyeOffset().z);
    }
}
