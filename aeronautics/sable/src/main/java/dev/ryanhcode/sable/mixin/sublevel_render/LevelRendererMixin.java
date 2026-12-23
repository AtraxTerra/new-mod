package dev.ryanhcode.sable.mixin.sublevel_render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.EntityRenderTransform;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderTransforms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.neoforged.neoforge.client.CustomBlockOutlineRenderer;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Submits what is in plots at the pose of its sub-level.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "isSectionCompiledAndVisible", at = @At("HEAD"), cancellable = true)
    private void sable$isPlotSectionCompiled(final BlockPos pos, final CallbackInfoReturnable<Boolean> cir) {
        final ClientLevel level = Minecraft.getInstance().level;
        final SubLevelContainer container = level == null ? null : SubLevelContainer.getContainer(level);
        final int x = SectionPos.blockToSectionCoord(pos.getX());
        final int z = SectionPos.blockToSectionCoord(pos.getZ());

        if (container != null && container.inBounds(x, z)) {
            cir.setReturnValue(Sable.HELPER.getContainingClient(pos) instanceof final ClientSubLevel subLevel
                    && subLevel.getRenderData() != null
                    && subLevel.getRenderData().isSectionCompiled(x, SectionPos.blockToSectionCoord(pos.getY()), z));
        }
    }

    @WrapOperation(method = "submitEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"))
    private void sable$submitEntity(final EntityRenderDispatcher instance, final EntityRenderState state, final CameraRenderState camera,
                                    final double x, final double y, final double z, final PoseStack poseStack, final SubmitNodeCollector collector, final Operation<Void> original) {
        final Quaternionf orientation = state.getRenderData(EntityRenderTransform.SUB_LEVEL_ORIENTATION);

        if (orientation == null) {
            original.call(instance, state, camera, x, y, z, poseStack, collector);
            return;
        }

        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(orientation);
        original.call(instance, state, SubLevelRenderTransforms.localCamera(camera, camera.pos, new Quaterniond(orientation)), 0.0, 0.0, 0.0, poseStack, collector);
        poseStack.popPose();
    }

    @WrapOperation(method = "submitBlockEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private void sable$submitBlockEntity(final BlockEntityRenderDispatcher instance, final BlockEntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera, final Operation<Void> original) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(state.blockPos);

        if (subLevel == null) {
            original.call(instance, state, poseStack, collector, camera);
            return;
        }

        poseStack.pushPose();
        this.sable$applyBlock(poseStack, subLevel, camera, state.blockPos);
        original.call(instance, state, poseStack, collector, SubLevelRenderTransforms.localCamera(camera, subLevel.renderPose()));
        poseStack.popPose();
    }

    /**
     * Replaces the translation to the block before its model is taken.
     */
    @WrapOperation(method = "submitBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V"))
    private void sable$translateBlockDamage(final PoseStack instance, final double x, final double y, final double z, final Operation<Void> original,
                                            @Local(argsOnly = true) final LevelRenderState levelState, @Local final BlockPos pos) {
        this.sable$translateBlock(instance, x, y, z, original, levelState, pos);
    }

    @WrapOperation(method = "submitBlockOutline", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V"))
    private void sable$translateOutline(final PoseStack instance, final double x, final double y, final double z, final Operation<Void> original,
                                        @Local(argsOnly = true) final LevelRenderState levelState, @Local final BlockPos pos) {
        this.sable$translateBlock(instance, x, y, z, original, levelState, pos);
    }

    /**
     * Custom outlines translate to the block themselves, relative to the camera of the level state.
     */
    @WrapOperation(method = "submitBlockOutline", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/CustomBlockOutlineRenderer;render(Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/state/level/LevelRenderState;)Z"))
    private boolean sable$submitCustomOutline(final CustomBlockOutlineRenderer instance, final BlockOutlineRenderState state, final SubmitNodeCollector collector, final PoseStack poseStack, final LevelRenderState levelState, final Operation<Boolean> original) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(state.pos());

        if (subLevel == null) {
            return original.call(instance, state, collector, poseStack, levelState);
        }

        final CameraRenderState camera = levelState.cameraRenderState;
        final CameraRenderState local = SubLevelRenderTransforms.localCamera(camera, subLevel.renderPose());

        // The local camera is at the origin of the pose, so only the orientation and the scale are left
        final Pose3dc pose = subLevel.renderPose();
        poseStack.pushPose();
        poseStack.mulPose(new Quaternionf(pose.orientation()));
        poseStack.scale((float) pose.scale().x(), (float) pose.scale().y(), (float) pose.scale().z());
        levelState.cameraRenderState = local;
        try {
            return original.call(instance, state, collector, poseStack, levelState);
        } finally {
            levelState.cameraRenderState = camera;
            poseStack.popPose();
        }
    }

    @Unique
    private void sable$translateBlock(final PoseStack poseStack, final double x, final double y, final double z, final Operation<Void> original, final LevelRenderState levelState, final BlockPos pos) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(pos);

        if (subLevel == null) {
            original.call(poseStack, x, y, z);
        } else {
            SubLevelRenderTransforms.applyBlock(poseStack, subLevel.renderPose(), levelState.cameraRenderState.pos, pos);
        }
    }

    /**
     * The pose is already translated to the plot, which is too far away for floats. It starts from the identity in vanilla.
     */
    @Unique
    private void sable$applyBlock(final PoseStack poseStack, final ClientSubLevel subLevel, final CameraRenderState camera, final BlockPos pos) {
        poseStack.setIdentity();
        SubLevelRenderTransforms.applyBlock(poseStack, subLevel.renderPose(), camera.pos, pos);
    }
}
