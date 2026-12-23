package dev.eriksonn.aeronautics.client.behaviour;

import com.zurrtum.create.client.content.contraptions.DirectionalExtenderScrollOptionSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class GyroscopicBearingValueBox extends DirectionalExtenderScrollOptionSlot {

    public GyroscopicBearingValueBox() {
        super((state, side) -> state.getValue(BlockStateProperties.FACING).getAxis() != side.getAxis());
    }

    @Override
    public Vec3 getLocalOffset(final BlockState state) {
        return super.getLocalOffset(state).add(Vec3.atLowerCornerOf(state.getValue(BlockStateProperties.FACING).getUnitVec3i()).scale(-0.125));
    }
}
