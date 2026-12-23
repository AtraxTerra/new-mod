package dev.eriksonn.aeronautics.client.behaviour;

import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class HotAirBurnerValueBox extends ValueBoxTransform.Sided {

    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 14);
    }

    @Override
    public float getScale() {
        return 0.45f;
    }

    @Override
    protected boolean isSideActive(final BlockState state, final Direction direction) {
        return direction != Direction.UP;
    }

    @Override
    public Vec3 getLocalOffset(final BlockState state) {
        if (this.getSide() == Direction.DOWN) {
            return VecHelper.voxelSpace(8, 0, 8);
        }

        final Vec3 location = this.getSouthLocation().add(VecHelper.voxelSpace(0, -3, 1.75));
        return VecHelper.rotateCentered(location, AngleHelper.horizontalAngle(this.getSide()), Direction.Axis.Y);
    }
}
