package dev.ryanhcode.sable.sublevel.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Vector3dc;

/**
 * Moves what vanilla draws relative to the camera into the space of a sub-level.
 */
public final class SubLevelRenderTransforms {

    private SubLevelRenderTransforms() {
    }

    /**
     * Applies the transformation of a block in a plot. The pose must be the one of the camera.
     */
    public static void applyBlock(final PoseStack poseStack, final Pose3dc pose, final Vec3 camera, final BlockPos pos) {
        final Vector3dc position = pose.position();
        final Vector3dc rotationPoint = pose.rotationPoint();
        final Vector3dc scale = pose.scale();

        poseStack.translate(position.x() - camera.x, position.y() - camera.y, position.z() - camera.z);
        poseStack.mulPose(new Quaternionf(pose.orientation()));
        poseStack.scale((float) scale.x(), (float) scale.y(), (float) scale.z());
        poseStack.translate(pos.getX() - rotationPoint.x(), pos.getY() - rotationPoint.y(), pos.getZ() - rotationPoint.z());
    }

    /**
     * @return the camera seen from a rotated space, for billboards and effects that depend on the view
     */
    public static CameraRenderState localCamera(final CameraRenderState camera, final Vec3 localPosition, final Quaterniondc orientation) {
        final CameraRenderState local = new CameraRenderState();
        final Quaternionf rotation = new Quaternionf(orientation);

        local.pos = localPosition;
        local.blockPos = BlockPos.containing(localPosition);
        local.orientation = rotation.conjugate(new Quaternionf()).mul(camera.orientation);
        local.xRot = camera.xRot;
        local.yRot = camera.yRot;
        local.initialized = camera.initialized;
        local.isPanoramicMode = camera.isPanoramicMode;
        local.isFrustumCaptured = camera.isFrustumCaptured;
        local.smartCull = camera.smartCull;
        local.cullFrustum = camera.cullFrustum;
        local.fogType = camera.fogType;
        local.fogData = camera.fogData;
        local.hudFov = camera.hudFov;
        local.depthFar = camera.depthFar;
        local.projectionMatrix = camera.projectionMatrix;
        local.viewRotationMatrix = camera.viewRotationMatrix.rotate(rotation, new org.joml.Matrix4f());
        local.entityRenderState = camera.entityRenderState;
        return local;
    }

    public static CameraRenderState localCamera(final CameraRenderState camera, final Pose3dc pose) {
        return localCamera(camera, pose.transformPositionInverse(camera.pos), pose.orientation());
    }
}
