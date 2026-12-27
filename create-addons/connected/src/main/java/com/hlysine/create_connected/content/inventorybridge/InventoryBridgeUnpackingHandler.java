package com.hlysine.create_connected.content.inventorybridge;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllUnpackingHandlers;
import com.zurrtum.create.api.packager.unpacking.UnpackingHandler;
import com.zurrtum.create.infrastructure.component.PackageOrderWithCrafts;
import com.zurrtum.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public enum InventoryBridgeUnpackingHandler implements UnpackingHandler {
    INSTANCE;

    @Override
    public boolean unpack(Level level, BlockPos pos, BlockState state, Direction side, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate) {
        if (level.getBlockEntity(pos) instanceof InventoryBridgeBlockEntity bridge) {
            if (tryCrafter(level, pos, InventoryBridgeBlock.getNegativeTarget(state), bridge.negativeFilter, items, orderContext))
                return unpackIntoCrafter(level, pos, InventoryBridgeBlock.getNegativeTarget(state), items, orderContext, simulate);
            if (tryCrafter(level, pos, InventoryBridgeBlock.getPositiveTarget(state), bridge.positiveFilter, items, orderContext))
                return unpackIntoCrafter(level, pos, InventoryBridgeBlock.getPositiveTarget(state), items, orderContext, simulate);
        }
        return AllUnpackingHandlers.DEFAULT.unpack(level, pos, state, side, items, orderContext, simulate);
    }

    private static boolean tryCrafter(Level level, BlockPos pos, Direction target, ServerFilteringBehaviour filter, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext) {
        if (!level.getBlockState(pos.relative(target)).is(AllBlocks.MECHANICAL_CRAFTER))
            return false;
        for (ItemStack item : items) {
            if (!filter.test(item))
                return false;
        }
        return unpackIntoCrafter(level, pos, target, copyItems(items), orderContext, true);
    }

    private static boolean unpackIntoCrafter(Level level, BlockPos pos, Direction target, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate) {
        BlockPos targetPos = pos.relative(target);
        return AllUnpackingHandlers.MECHANICAL_CRAFTER.unpack(level, targetPos, level.getBlockState(targetPos), target, items, orderContext, simulate);
    }

    private static List<ItemStack> copyItems(List<ItemStack> items) {
        List<ItemStack> copy = new ArrayList<>(items.size());
        for (ItemStack item : items) {
            copy.add(item.copy());
        }
        return copy;
    }
}
