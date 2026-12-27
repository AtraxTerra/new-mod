package com.hlysine.create_connected.content.inventoryaccessport;

import com.hlysine.create_connected.content.inventorybridge.InventoryBridgeBlock;
import com.zurrtum.create.foundation.item.ItemHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The inventory next to a block, shown as if it were the one of that block.
 * <p>
 * It is looked up again whenever the game has moved on, so that no item is ever taken from an inventory which is gone,
 * or put in one.
 */
public class ForwardedInventory implements ResourceHandler<ItemResource> {

    private final BlockEntity owner;
    private final Supplier<Direction> direction;
    private final Predicate<ItemStack> filter;

    private boolean closed;
    private boolean busy;
    private long lookedUpAt = Long.MIN_VALUE;
    private @Nullable ResourceHandler<ItemResource> target;

    public ForwardedInventory(BlockEntity owner, Supplier<Direction> direction, Predicate<ItemStack> filter) {
        this.owner = owner;
        this.direction = direction;
        this.filter = filter;
    }

    /**
     * The inventory of a block. Never one of the blocks which forward another one: a chain of them could be a loop.
     */
    public static @Nullable ResourceHandler<ItemResource> find(Level level, BlockPos pos, @Nullable Direction side) {
        if (!level.isLoaded(pos))
            return null;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof InventoryAccessPortBlock || state.getBlock() instanceof InventoryBridgeBlock)
            return null;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, state, blockEntity, side);
        if (handler != null)
            return handler;
        // some of Create's blocks, such as item vaults, only have the container Create uses itself
        Container container = ItemHelper.getInventory(level, pos, state, blockEntity, side);
        if (container == null)
            return null;
        return container instanceof WorldlyContainer worldly
                ? new WorldlyContainerWrapper(worldly, side)
                : VanillaContainerWrapper.of(container);
    }

    public BlockPos getTargetPos() {
        return owner.getBlockPos().relative(direction.get());
    }

    public Direction getTargetSide() {
        return direction.get().getOpposite();
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    /**
     * To be called when the neighbours change: what was found this tick may not be there anymore.
     */
    public void forget() {
        lookedUpAt = Long.MIN_VALUE;
        target = null;
    }

    private @Nullable ResourceHandler<ItemResource> target() {
        Level level = owner.getLevel();
        if (closed || level == null || level.isClientSide() || owner.isRemoved())
            return null;
        long now = level.getGameTime();
        if (lookedUpAt != now) {
            lookedUpAt = now;
            target = find(level, getTargetPos(), getTargetSide());
        }
        return target;
    }

    public boolean isAttached() {
        return target() != null;
    }

    /**
     * Other mods may well lead back here from the target.
     */
    private <T> T ask(Function<ResourceHandler<ItemResource>, T> question, T otherwise) {
        if (busy)
            return otherwise;
        busy = true;
        try {
            ResourceHandler<ItemResource> target = target();
            return target == null ? otherwise : question.apply(target);
        } finally {
            busy = false;
        }
    }

    private boolean accepts(ItemResource resource) {
        return !resource.isEmpty() && filter.test(resource.toStack());
    }

    /**
     * An item which is filtered out can't be seen either.
     */
    private boolean isVisible(ResourceHandler<ItemResource> target, int index) {
        return index < target.size() && accepts(target.getResource(index));
    }

    @Override
    public int size() {
        return ask(ResourceHandler::size, 0);
    }

    @Override
    public ItemResource getResource(int index) {
        return ask(target -> isVisible(target, index) ? target.getResource(index) : ItemResource.EMPTY, ItemResource.EMPTY);
    }

    @Override
    public long getAmountAsLong(int index) {
        return ask(target -> isVisible(target, index) ? target.getAmountAsLong(index) : 0L, 0L);
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return ask(target -> index < target.size() ? target.getCapacityAsLong(index, resource) : 0L, 0L);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return ask(target -> index < target.size() && accepts(resource) && target.isValid(index, resource), false);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return ask(target -> index < target.size() && accepts(resource) ? target.insert(index, resource, amount, transaction) : 0, 0);
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        return ask(target -> accepts(resource) ? target.insert(resource, amount, transaction) : 0, 0);
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return ask(target -> index < target.size() && accepts(resource) ? target.extract(index, resource, amount, transaction) : 0, 0);
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        return ask(target -> accepts(resource) ? target.extract(resource, amount, transaction) : 0, 0);
    }
}
