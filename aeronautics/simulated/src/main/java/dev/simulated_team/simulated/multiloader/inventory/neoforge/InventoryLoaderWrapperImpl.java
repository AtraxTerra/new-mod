package dev.simulated_team.simulated.multiloader.inventory.neoforge;

import dev.simulated_team.simulated.multiloader.inventory.InventoryLoaderWrapper;
import dev.simulated_team.simulated.multiloader.inventory.ItemInfoWrapper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

public class InventoryLoaderWrapperImpl extends InventoryLoaderWrapper {

    private final ResourceHandler<ItemResource> attachedInventory;

    public InventoryLoaderWrapperImpl(final ResourceHandler<ItemResource> attachedInventory) {
        this.attachedInventory = attachedInventory;
    }

    private void onModified(final boolean extraction) {
        if (this.callback != null) {
            this.callback.accept(extraction);
        }
    }

    private ItemStack extract(final Predicate<ItemResource> filter, final int maxAmount, final boolean simulate, final boolean exact) {
        try (final Transaction transaction = Transaction.openRoot()) {
            final ResourceStack<ItemResource> extracted = ResourceHandlerUtil.extractFirst(this.attachedInventory, filter, maxAmount, transaction);

            if (extracted == null || extracted.isEmpty() || exact && extracted.amount() < maxAmount) {
                return ItemStack.EMPTY;
            }

            if (!simulate) {
                transaction.commit();
                this.onModified(true);
            }

            return extracted.resource().toStack(extracted.amount());
        }
    }

    @Override
    public ItemStack extractAny(final int maxAmount, final boolean simulate, final boolean exact) {
        return this.extract(resource -> true, maxAmount, simulate, exact);
    }

    @Override
    public int insertGeneral(final ItemInfoWrapper info, final int amountToInsert, final boolean simulate) {
        if (amountToInsert <= 0) {
            return 0;
        }

        try (final Transaction transaction = Transaction.openRoot()) {
            final ItemResource resource = ItemResource.of(ItemInfoWrapper.generateFromInfo(info));
            final int inserted = ResourceHandlerUtil.insertStacking(this.attachedInventory, resource, amountToInsert, transaction);

            if (inserted > 0 && !simulate) {
                transaction.commit();
                this.onModified(false);
            }

            return inserted;
        }
    }

    @Override
    public ItemStack insertSlot(final ItemStack stack, final int slot, final boolean simulate) {
        if (stack.isEmpty()) {
            return stack;
        }

        try (final Transaction transaction = Transaction.openRoot()) {
            final int inserted = this.attachedInventory.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);

            if (inserted > 0 && !simulate) {
                transaction.commit();
                this.onModified(false);
            }

            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }

    @Override
    public int extractGeneral(final ItemInfoWrapper info, final int amountToExtract, final boolean simulate) {
        return this.extract(resource -> resource.is(info.type()), amountToExtract, simulate, false).getCount();
    }

    @Override
    public ItemStack extractSlot(final int index, final int amountToExtract, final boolean simulate) {
        final ItemResource resource = this.attachedInventory.getResource(index);
        if (resource.isEmpty() || amountToExtract <= 0) {
            return ItemStack.EMPTY;
        }

        try (final Transaction transaction = Transaction.openRoot()) {
            final int extracted = this.attachedInventory.extract(index, resource, amountToExtract, transaction);

            if (extracted > 0 && !simulate) {
                transaction.commit();
                this.onModified(true);
            }

            return extracted > 0 ? resource.toStack(extracted) : ItemStack.EMPTY;
        }
    }

    @Override
    public int getContainerSize() {
        return this.attachedInventory.size();
    }

    @Override
    public int getMaxStackSize() {
        return this.attachedInventory.getCapacityAsInt(0, ItemResource.EMPTY);
    }

    @Override
    public @NotNull ItemStack getItem(final int slot) {
        return ItemUtil.getStack(this.attachedInventory, slot);
    }

    /**
     * The attached inventory itself, with changes made by others reported to the callback
     */
    ResourceHandler<ItemResource> asHandler() {
        final RootCommitJournal extractions = new RootCommitJournal(() -> this.onModified(true));
        final RootCommitJournal insertions = new RootCommitJournal(() -> this.onModified(false));

        return new DelegatingResourceHandler<>(this.attachedInventory) {
            @Override
            public int insert(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
                final int inserted = super.insert(index, resource, amount, transaction);
                if (inserted > 0) {
                    insertions.updateSnapshots(transaction);
                }
                return inserted;
            }

            @Override
            public int insert(final ItemResource resource, final int amount, final TransactionContext transaction) {
                final int inserted = super.insert(resource, amount, transaction);
                if (inserted > 0) {
                    insertions.updateSnapshots(transaction);
                }
                return inserted;
            }

            @Override
            public int extract(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
                final int extracted = super.extract(index, resource, amount, transaction);
                if (extracted > 0) {
                    extractions.updateSnapshots(transaction);
                }
                return extracted;
            }

            @Override
            public int extract(final ItemResource resource, final int amount, final TransactionContext transaction) {
                final int extracted = super.extract(resource, amount, transaction);
                if (extracted > 0) {
                    extractions.updateSnapshots(transaction);
                }
                return extracted;
            }
        };
    }
}
