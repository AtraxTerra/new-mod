package dev.ryanhcode.sable.mixin.respawn_point.sleeping;

import dev.ryanhcode.sable.sublevel.render.EntityRenderTransform;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.context.ContextKey;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @Unique
    private static final ContextKey<Quaternionf> sable$BED_ORIENTATION = new ContextKey<>(Sable.sablePath("bed_orientation"));

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void sable$extractBedOrientation(final LivingEntity livingEntity, final LivingEntityRenderState state, final float partialTicks, final CallbackInfo ci) {
        Quaternionf orientation = null;

        if (state.bedOrientation != null && livingEntity.getSleepingPos().isPresent()
                && Sable.HELPER.getContaining(livingEntity.level(), livingEntity.getSleepingPos().get()) instanceof final ClientSubLevel subLevel) {
            orientation = new Quaternionf(subLevel.renderPose().orientation());
        }
        state.setRenderData(sable$BED_ORIENTATION, orientation);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void sable$rotateToBed(final CallbackInfo ci, @Local(argsOnly = true) final LivingEntityRenderState state, @Local(argsOnly = true) final PoseStack poseStack) {
        final Quaternionf orientation = state.getRenderData(sable$BED_ORIENTATION);

        // Entities with a custom orientation are already rotated as a whole
        if (orientation != null && state.getRenderData(EntityRenderTransform.ROTATION) == null) {
            poseStack.mulPose(orientation);
        }
    }
}
