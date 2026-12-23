package dev.eriksonn.aeronautics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.contraptions.render.ControlledContraptionEntityRenderer;
import com.zurrtum.create.content.contraptions.ControlledContraptionEntity;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.contraption.PropellerBearingContraptionEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PropellerContraptionRenderer extends ControlledContraptionEntityRenderer {

    /**
     * How far the joint that tilts is from the middle of the contraption
     */
    private static final float JOINT_OFFSET = 12.0f / 16.0f;

    public PropellerContraptionRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public PoseStack.Pose createTransform(final ControlledContraptionEntity entity, final float partialTicks) {
        final PoseStack.Pose pose = new PoseStack.Pose();
        transform((PropellerBearingContraptionEntity) entity, pose, partialTicks);
        return pose;
    }

    public static void transform(final PropellerBearingContraptionEntity entity, final PoseStack.Pose pose, final float partialTicks) {
        final Vector3f joint = entity.direction.step().mul(JOINT_OFFSET);

        SuperByteBuffer.nudge(pose, entity.getId());
        pose.translate(0.5f - joint.x, 0.5f - joint.y, 0.5f - joint.z);
        pose.rotate(entity.getInterpolatedQuat(partialTicks));
        pose.translate(joint.x, joint.y, joint.z);

        final Direction.Axis axis = entity.getRotationAxis();
        if (axis != null) {
            final Vector3f normal = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE).step();
            pose.rotate(new Quaternionf().setAngleAxis(Mth.DEG_TO_RAD * entity.getAngle(partialTicks), normal.x, normal.y, normal.z));
        }

        pose.translate(-0.5f, -0.5f, -0.5f);
    }
}
