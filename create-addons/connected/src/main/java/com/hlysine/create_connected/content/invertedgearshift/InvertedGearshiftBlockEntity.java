package com.hlysine.create_connected.content.invertedgearshift;

import com.hlysine.create_connected.registries.CCBlockEntityTypes;
import com.zurrtum.create.content.kinetics.transmission.GearshiftBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class InvertedGearshiftBlockEntity extends GearshiftBlockEntity {

    public InvertedGearshiftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(pos, state);
    }

    /**
     * The constructor of the parent class has a type of its own.
     */
    @Override
    public BlockEntityType<?> getType() {
        return CCBlockEntityTypes.INVERTED_GEARSHIFT.get();
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (hasSource()) {
            if (face != getSourceFacing() && !getBlockState().getValue(BlockStateProperties.POWERED))
                return -1;
        }
        return 1;
    }

}
