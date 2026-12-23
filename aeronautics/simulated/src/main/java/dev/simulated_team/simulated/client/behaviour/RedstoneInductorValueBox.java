package dev.simulated_team.simulated.client.behaviour;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class RedstoneInductorValueBox extends ValueBoxTransform {

    @Override
    public Vec3 getLocalOffset(final BlockState blockState) {
        return new Vec3(0.5, 5.5f / 16.0f, 0.5);
    }

    @Override
    public void rotate(final BlockState blockState, final PoseStack poseStack) {
        final float yRot = AngleHelper.horizontalAngle(blockState.getValue(BlockStateProperties.HORIZONTAL_FACING)) + 180;
        TransformStack.of(poseStack)
                .rotateYDegrees(yRot)
                .rotateXDegrees(90);
    }

    @Override
    public float getScale() {
        return 0.5f;
    }
}
