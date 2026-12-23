package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.simulated_team.simulated.content.blocks.util.AbstractDirectionalAxisBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class VelocitySensorValueBox extends ValueBoxTransform.Sided {

    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 12.8);
    }

    @Override
    public float getScale() {
        return 0.35f;
    }

    @Override
    protected boolean isSideActive(final BlockState state, final Direction direction) {
        return AbstractDirectionalAxisBlock.getAxis(state) == direction.getAxis();
    }
}
