package dev.simulated_team.simulated.client.behaviour;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.simulated_team.simulated.content.blocks.torsion_spring.TorsionSpringBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class TorsionSpringValueBox extends ValueBoxTransform.Sided {
    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 15.5);
    }

    @Override
    public Vec3 getLocalOffset(final BlockState state) {
        return super.getLocalOffset(state)
                .add(Vec3.atLowerCornerOf(state.getValue(TorsionSpringBlock.FACING).getUnitVec3i()).scale(-5 / 16f));
    }

    @Override
    public void rotate(final BlockState state, final PoseStack ms) {
        if (!this.getSide().getAxis().isHorizontal()) {
            TransformStack.of(ms)
                    .rotateY((AngleHelper.horizontalAngle(state.getValue(TorsionSpringBlock.FACING)) + 180) * (float) Math.PI / 180);
        }
        super.rotate(state, ms);
    }

    @Override
    public boolean testHit(final LevelAccessor level, final BlockPos pos, final BlockState state, final Vec3 localHit) {
        final Vec3 offset = this.getLocalOffset(state);
        if (offset == null) {
            return false;
        }
        return localHit.distanceTo(offset) < this.scale / 1.5f;
    }

    @Override
    protected boolean isSideActive(final BlockState state, final Direction direction) {
        return direction.getAxis() != state.getValue(TorsionSpringBlock.FACING).getAxis();
    }
}
