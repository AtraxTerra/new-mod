package dev.simulated_team.simulated.client.behaviour;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.content.redstone.DirectedDirectionalBlock;
import dev.simulated_team.simulated.content.blocks.lasers.optical_sensor.OpticalSensorBlock;
import java.awt.*;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class OpticalSensorFilterValueBox extends ValueBoxTransform.Sided {

    @Override
    protected boolean isSideActive(final BlockState state, final Direction direction) {
        return (switch (state.getValue(OpticalSensorBlock.TARGET)) {
            case FLOOR, CEILING -> state.getValue(OpticalSensorBlock.FACING);
            default -> Direction.UP;
        }).getAxis() == direction.getAxis();
    }

    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 15.5);
    }

    @Override
    public void rotate(final BlockState state, final PoseStack ms) {
        super.rotate(state, ms);
        final Direction facing = state.getValue(DirectedDirectionalBlock.FACING);
        if (facing.getAxis() == Direction.Axis.Y)
            return;
        if (this.getSide() != Direction.UP)
            return;
        TransformStack.of(ms)
                .rotateZDegrees(-AngleHelper.horizontalAngle(facing) + 180);
    }
}
