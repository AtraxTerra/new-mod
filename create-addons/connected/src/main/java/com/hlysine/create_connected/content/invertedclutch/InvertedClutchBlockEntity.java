package com.hlysine.create_connected.content.invertedclutch;

import com.hlysine.create_connected.registries.CCBlockEntityTypes;
import com.zurrtum.create.content.kinetics.transmission.ClutchBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class InvertedClutchBlockEntity extends ClutchBlockEntity {

    public InvertedClutchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(pos, state);
    }

    /**
     * The constructor of the parent class has a type of its own.
     */
    @Override
    public BlockEntityType<?> getType() {
        return CCBlockEntityTypes.INVERTED_CLUTCH.get();
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (hasSource()) {
            if (face != getSourceFacing() && !getBlockState().getValue(BlockStateProperties.POWERED))
                return 0;
        }
        return 1;
    }

}
