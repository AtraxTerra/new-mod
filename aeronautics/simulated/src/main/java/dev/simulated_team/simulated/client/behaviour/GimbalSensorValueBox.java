package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.simulated_team.simulated.content.blocks.gimbal_sensor.GimbalSensorBlock;
import dev.simulated_team.simulated.content.blocks.gimbal_sensor.GimbalSensorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class GimbalSensorValueBox extends ValueBoxTransform.Sided {
    private final GimbalSensorBlockEntity be;

    public GimbalSensorValueBox(final GimbalSensorBlockEntity be) {
        this.be = be;
    }

    @Override
    public void fromSide(final Direction direction) {
        super.fromSide(direction);
        this.be.axisBehaviour.setSettingsSide(direction);
    }

    @Override
    protected boolean isSideActive(final BlockState state, final Direction direction) {
        return direction.getAxis().isHorizontal();
    }

    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 16);
    }

    @Override
    public boolean testHit(final LevelAccessor level, final BlockPos pos, final BlockState state, final Vec3 localHit) {
        final Vec3 offset = this.getLocalOffset(state);

        if (offset == null)
            return false;

        return localHit.distanceTo(offset) < this.scale / 1.5f;
    }

}
