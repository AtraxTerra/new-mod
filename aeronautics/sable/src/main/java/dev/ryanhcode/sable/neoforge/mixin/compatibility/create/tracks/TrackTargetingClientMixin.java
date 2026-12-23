package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.tracks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.trains.track.TrackBlockRenderState;
import com.zurrtum.create.client.content.trains.track.TrackTargetingClient;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Draws the preview of a station, signal or observer at the pose of the sub-level of its track
 */
@Mixin(TrackTargetingClient.class)
public class TrackTargetingClientMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/client/content/trains/track/TrackBlockRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"))
    private static void sable$submit(final TrackBlockRenderState instance, final PoseStack poseStack, final SubmitNodeCollector collector, final Operation<Void> original, @Local final BlockPos pos, @Local(argsOnly = true) final Vec3 camera) {
        if (!(Sable.HELPER.getContainingClient(pos) instanceof final ClientSubLevel subLevel)) {
            original.call(instance, poseStack, collector);
            return;
        }

        // The state starts with a translation from the camera to the block
        final Vec3 renderPos = subLevel.renderPose().transformPosition(Vec3.atLowerCornerOf(pos));
        poseStack.pushPose();
        poseStack.translate(renderPos.x - camera.x, renderPos.y - camera.y, renderPos.z - camera.z);
        poseStack.mulPose(new Quaternionf(subLevel.renderPose().orientation()));
        poseStack.translate(camera.x - pos.getX(), camera.y - pos.getY(), camera.z - pos.getZ());
        original.call(instance, poseStack, collector);
        poseStack.popPose();
    }
}
