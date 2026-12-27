package com.hlysine.create_connected.client.behaviour;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

public class ClutchValueBox extends CenteredSideValueBoxTransform {
    public ClutchValueBox() {
        super((state, side) -> state.getValue(FACING).getAxis() != side.getAxis());
    }

    @Override
    public void rotate(BlockState state, PoseStack ms) {
        Direction side = getSide();
        if (side.getAxis() == Direction.Axis.Y)
            TransformStack.of(ms).rotateYDegrees(180 + AngleHelper.horizontalAngle(state.getValue(FACING)));
        super.rotate(state, ms);
    }
}
