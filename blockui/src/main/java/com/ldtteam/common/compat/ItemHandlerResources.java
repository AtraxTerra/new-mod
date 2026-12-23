package com.ldtteam.common.compat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Exposes an {@link IItemHandlerModifiable} as transactional resource handler, so it can be registered as item capability.
 * Changes are applied at once, a rolled back transaction writes the previous stacks back.
 */
public final class ItemHandlerResources implements ResourceHandler<ItemResource>
{
    private final IItemHandlerModifiable    handler;
    private final Map<Integer, SlotJournal> journals = new HashMap<>();

    private ItemHandlerResources(final IItemHandlerModifiable handler)
    {
        this.handler = handler;
    }

    /**
     * @return null if there is no handler or it can't be rolled back
     */
    public static @Nullable ResourceHandler<ItemResource> of(@Nullable final IItemHandler handler)
    {
        return handler instanceof final IItemHandlerModifiable modifiable ? new ItemHandlerResources(modifiable) : null;
    }

    @Override
    public int size()
    {
        return handler.getSlots();
    }

    @Override
    public ItemResource getResource(final int index)
    {
        return ItemResource.of(handler.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(final int index)
    {
        return handler.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(final int index, final ItemResource resource)
    {
        final int limit = handler.getSlotLimit(index);
        return resource.isEmpty() ? limit : Math.min(limit, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(final int index, final ItemResource resource)
    {
        return handler.isItemValid(index, resource.toStack());
    }

    @Override
    public int insert(final int index, final ItemResource resource, final int amount, final TransactionContext transaction)
    {
        if (resource.isEmpty() || amount <= 0)
        {
            return 0;
        }

        final int accepted = amount - handler.insertItem(index, resource.toStack(amount), true).getCount();
        if (accepted <= 0)
        {
            return 0;
        }

        journal(index).updateSnapshots(transaction);
        return accepted - handler.insertItem(index, resource.toStack(accepted), false).getCount();
    }

    @Override
    public int extract(final int index, final ItemResource resource, final int amount, final TransactionContext transaction)
    {
        if (resource.isEmpty() || amount <= 0 || !resource.matches(handler.getStackInSlot(index))
            || handler.extractItem(index, amount, true).isEmpty())
        {
            return 0;
        }

        journal(index).updateSnapshots(transaction);
        return handler.extractItem(index, amount, false).getCount();
    }

    private SlotJournal journal(final int index)
    {
        return journals.computeIfAbsent(index, SlotJournal::new);
    }

    private final class SlotJournal extends SnapshotJournal<ItemStack>
    {
        private final int slot;

        private SlotJournal(final int slot)
        {
            this.slot = slot;
        }

        @Override
        protected ItemStack createSnapshot()
        {
            return handler.getStackInSlot(slot).copy();
        }

        @Override
        protected void revertToSnapshot(final ItemStack snapshot)
        {
            handler.setStackInSlot(slot, snapshot);
        }
    }
}
