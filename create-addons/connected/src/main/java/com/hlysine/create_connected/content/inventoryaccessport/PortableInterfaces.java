package com.hlysine.create_connected.content.inventoryaccessport;

import com.hlysine.create_connected.content.inventorybridge.InventoryBridgeBlockEntity;
import com.zurrtum.create.AllBlocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Packagers don't work with portable storage interfaces, not even through one of the blocks of this mod.
 */
public final class PortableInterfaces {

    private PortableInterfaces() {
    }

    public static boolean isBehind(@Nullable BlockEntity blockEntity) {
        if (blockEntity instanceof InventoryAccessPortBlockEntity port)
            return isInterface(port.getAttachedBlock());
        if (blockEntity instanceof InventoryBridgeBlockEntity bridge)
            return isInterface(bridge.getNegativeAttachedBlock()) || isInterface(bridge.getPositiveAttachedBlock());
        return false;
    }

    private static boolean isInterface(@Nullable BlockState state) {
        return state != null && state.is(AllBlocks.PORTABLE_STORAGE_INTERFACE);
    }
}
