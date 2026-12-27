package com.hlysine.create_connected.content.fluidvessel;

import com.zurrtum.create.api.contraption.storage.fluid.MountedFluidStorageType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FluidVesselMountedStorageType extends MountedFluidStorageType<FluidVesselMountedStorage> {
    public FluidVesselMountedStorageType() {
        super(FluidVesselMountedStorage.CODEC);
    }

    @Override
    @Nullable
    public FluidVesselMountedStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        if (be instanceof FluidVesselBlockEntity vessel && vessel.isController())
            return FluidVesselMountedStorage.fromTank(vessel);
        return null;
    }
}
