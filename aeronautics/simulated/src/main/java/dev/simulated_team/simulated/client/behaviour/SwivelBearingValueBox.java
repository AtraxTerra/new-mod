package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.SwivelBearingBlock;
import java.util.function.BiPredicate;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SwivelBearingValueBox extends CenteredSideValueBoxTransform {
    public SwivelBearingValueBox(final BiPredicate<BlockState, Direction> allowedDirections) {
        super(allowedDirections);
    }

    @Override
    public Vec3 getLocalOffset(final BlockState state) {
        return super.getLocalOffset(state)
                .subtract(Vec3.atLowerCornerOf(state.getValue(SwivelBearingBlock.FACING).getUnitVec3i())
                        .scale(5 / 16f));
    }

    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 15.75);
    }

    @Override
    public float getScale() {
        return 0.35f;
    }
}
