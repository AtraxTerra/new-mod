package com.hlysine.create_connected.client.behaviour;

import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * On the four sides around the axis of a block, off its center.
 */
public class KineticBatteryValueBox extends ValueBoxTransform.Sided {

    private final double offset;

    public KineticBatteryValueBox(double offset) {
        this.offset = offset;
    }

    @Override
    protected boolean isSideActive(BlockState state, Direction side) {
        return state.getValue(KineticBatteryBlock.FACING).getAxis() != side.getAxis();
    }

    private static float roll(Direction facing, Direction side) {
        for (Pointing p : Pointing.values())
            if (p.getCombinedDirection(facing) == side)
                return p.getXRotation();
        return 0;
    }

    @Override
    public Vec3 getLocalOffset(BlockState state) {
        Direction facing = state.getValue(KineticBatteryBlock.FACING);
        float roll = roll(facing, getSide());
        if (facing == Direction.UP)
            roll += 180;

        Vec3 local = VecHelper.voxelSpace(8, 15.5, offset);
        local = VecHelper.rotateCentered(local, roll, Axis.Z);
        local = VecHelper.rotateCentered(local, AngleHelper.horizontalAngle(facing), Axis.Y);
        return VecHelper.rotateCentered(local, AngleHelper.verticalAngle(facing), Axis.X);
    }

    @Override
    public void rotate(BlockState state, PoseStack ms) {
        Direction facing = state.getValue(KineticBatteryBlock.FACING);
        if (facing.getAxis() == Axis.Y) {
            super.rotate(state, ms);
            return;
        }
        TransformStack.of(ms)
                .rotateYDegrees(AngleHelper.horizontalAngle(facing))
                .rotateXDegrees(90)
                .rotateYDegrees(roll(facing, getSide()));
    }

    @Override
    protected Vec3 getSouthLocation() {
        return Vec3.ZERO;
    }
}
