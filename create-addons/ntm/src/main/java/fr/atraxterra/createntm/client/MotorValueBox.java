package fr.atraxterra.createntm.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import fr.atraxterra.createntm.energy.ElectricBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The box of the speed: on the sides of the motor, between the shaft and the plug of the cable. */
public class MotorValueBox extends ValueBoxTransform.Sided {
    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 15.5);
    }

    @Override
    public Vec3 getLocalOffset(BlockState state) {
        return super.getLocalOffset(state).add(Vec3.atLowerCornerOf(state.getValue(ElectricBlock.FACING).getUnitVec3i()).scale(4 / 16.0));
    }

    @Override
    public void rotate(BlockState state, PoseStack ms) {
        super.rotate(state, ms);
        Direction facing = state.getValue(ElectricBlock.FACING);
        if (facing.getAxis() != Axis.Y && this.getSide() == Direction.UP) {
            TransformStack.of(ms).rotateZDegrees(-AngleHelper.horizontalAngle(facing) + 180);
        }
    }

    @Override
    protected boolean isSideActive(BlockState state, Direction side) {
        Direction facing = state.getValue(ElectricBlock.FACING);
        return side.getAxis() != facing.getAxis() && (facing.getAxis() == Axis.Y || side != Direction.DOWN);
    }
}
