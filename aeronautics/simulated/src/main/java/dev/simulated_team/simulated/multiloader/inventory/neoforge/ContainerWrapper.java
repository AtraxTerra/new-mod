package dev.simulated_team.simulated.multiloader.inventory.neoforge;

import dev.simulated_team.simulated.multiloader.inventory.AbstractContainer;
import dev.simulated_team.simulated.multiloader.inventory.ContainerSlot;
import dev.simulated_team.simulated.multiloader.inventory.InventoryLoaderWrapper;
import dev.simulated_team.simulated.multiloader.inventory.ItemInfoWrapper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Gives other mods access to the inventories of this mod
 */
public class ContainerWrapper {

    public static ResourceHandler<ItemResource> of(final AbstractContainer container) {
        if (container instanceof final InventoryLoaderWrapper wrapper) {
            return ((InventoryLoaderWrapperImpl) wrapper).asHandler();
        }

        final List<ResourceHandler<ItemResource>> slots = new ArrayList<>(container.getContainerSize());
        for (int i = 0; i < container.getContainerSize(); i++) {
            slots.add(new SlotHandler(container, i));
        }

        return new CombinedResourceHandler<>(slots);
    }

    private static class SlotHandler extends ItemStackResourceHandler {
        private final AbstractContainer container;
        private final int index;

        private SlotHandler(final AbstractContainer container, final int index) {
            this.container = container;
            this.index = index;
        }

        private ContainerSlot slot() {
            return this.container.getInventoryAsList().get(this.index);
        }

        @Override
        protected ItemStack getStack() {
            return this.slot().getStack();
        }

        @Override
        protected void setStack(final ItemStack stack) {
            this.slot().setStack(stack);
        }

        @Override
        protected boolean isValid(final ItemResource resource) {
            return this.slot().canInsert(ItemInfoWrapper.generateFromStack(resource.toStack()));
        }

        @Override
        protected int getCapacity(final ItemResource resource) {
            final int max = this.container.getMaxStackSize();
            return resource.isEmpty() ? max : Math.min(max, resource.getMaxStackSize());
        }

        @Override
        public int extract(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
            return this.slot().canExtract() ? super.extract(index, resource, amount, transaction) : 0;
        }
    }
}
