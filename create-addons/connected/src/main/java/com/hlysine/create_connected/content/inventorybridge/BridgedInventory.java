package com.hlysine.create_connected.content.inventorybridge;

import com.hlysine.create_connected.content.inventoryaccessport.ForwardedInventory;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * The slots of the two inventories next to a bridge, one after the other. Their number can change at any time.
 */
record BridgedInventory(ForwardedInventory negative, ForwardedInventory positive) implements ResourceHandler<ItemResource> {

    void setClosed(boolean closed) {
        negative.setClosed(closed);
        positive.setClosed(closed);
    }

    private ForwardedInventory partAt(int index) {
        return index < negative.size() ? negative : positive;
    }

    private int indexInPart(int index) {
        int size = negative.size();
        return index < size ? index : index - size;
    }

    @Override
    public int size() {
        return negative.size() + positive.size();
    }

    @Override
    public ItemResource getResource(int index) {
        return partAt(index).getResource(indexInPart(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return partAt(index).getAmountAsLong(indexInPart(index));
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return partAt(index).getCapacityAsLong(indexInPart(index), resource);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return partAt(index).isValid(indexInPart(index), resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return partAt(index).insert(indexInPart(index), resource, amount, transaction);
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        int inserted = negative.insert(resource, amount, transaction);
        return inserted == amount ? amount : inserted + positive.insert(resource, amount - inserted, transaction);
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return partAt(index).extract(indexInPart(index), resource, amount, transaction);
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        int extracted = negative.extract(resource, amount, transaction);
        return extracted == amount ? amount : extracted + positive.extract(resource, amount - extracted, transaction);
    }

    // the identity of this object is what tells one bridge, and one state of it, from another

    @Override
    public boolean equals(Object other) {
        return this == other;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}
