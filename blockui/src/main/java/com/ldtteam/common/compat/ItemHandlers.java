package com.ldtteam.common.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

/**
 * Item capability lookups which return the slot based handler instead of the transaction based one.
 */
public final class ItemHandlers
{
    private ItemHandlers()
    {
    }

    /**
     * Inventory inside of an item, changes are not written back to the given stack.
     */
    public static @Nullable IItemHandler of(final ItemStack stack)
    {
        return stack.isEmpty() ? null : wrap(ItemAccess.forStack(stack).getCapability(Capabilities.Item.ITEM));
    }

    public static @Nullable IItemHandler of(final Entity entity)
    {
        return wrap(entity.getCapability(Capabilities.Item.ENTITY, null));
    }

    public static @Nullable IItemHandler ofAutomation(final Entity entity, @Nullable final Direction side)
    {
        return wrap(entity.getCapability(Capabilities.Item.ENTITY_AUTOMATION, side));
    }

    public static @Nullable IItemHandler of(final Level level,
        final BlockPos pos,
        @Nullable final BlockState state,
        @Nullable final BlockEntity blockEntity,
        @Nullable final Direction side)
    {
        return wrap(level.getCapability(Capabilities.Item.BLOCK, pos, state, blockEntity, side));
    }

    private static @Nullable IItemHandler wrap(@Nullable final ResourceHandler<ItemResource> handler)
    {
        return handler == null ? null : IItemHandler.of(handler);
    }
}
