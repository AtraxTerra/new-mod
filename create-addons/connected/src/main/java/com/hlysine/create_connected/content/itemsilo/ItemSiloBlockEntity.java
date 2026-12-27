package com.hlysine.create_connected.content.itemsilo;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.registries.CCBlockEntityTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.api.packager.InventoryIdentifier;
import com.zurrtum.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.inventory.VersionedInventory;
import com.zurrtum.create.infrastructure.config.AllConfigs;
import com.zurrtum.create.infrastructure.items.ItemInventory;
import com.zurrtum.create.infrastructure.items.ItemStackHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * An item vault which stands upright.
 */
@EventBusSubscriber(modid = CreateConnected.MODID)
public class ItemSiloBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Inventory, Clearable {

    /**
     * The slots of the whole silo. Only built by its controller.
     */
    private @Nullable SiloInventory siloInventory;
    private @Nullable InventoryIdentifier invId;

    protected final ItemStackHandler inventory;
    protected @Nullable BlockPos controller;
    protected @Nullable BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int radius;
    protected int length;

    public ItemSiloBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inventory = new ItemStackHandler(AllConfigs.server().logistics.vaultCapacity.get());
        radius = 1;
        length = 1;
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, CCBlockEntityTypes.ITEM_SILO.get(), (silo, side) -> {
            SiloInventory slots = silo.getSiloInventory();
            return slots == null ? null : VanillaContainerWrapper.of(slots);
        });
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState oldState) {
        super.preRemoveSideEffects(pos, oldState);
        Containers.dropContents(level, pos, inventory);
        level.removeBlockEntity(pos);
        ConnectivityHandler.splitMulti(this);
    }

    protected void updateConnectivity() {
        updateConnectivity = false;
        if (level.isClientSide())
            return;
        if (!isController())
            return;
        ConnectivityHandler.formMulti(this);
    }

    protected void updateComparators() {
        ItemSiloBlockEntity controllerBE = getControllerBE();
        if (controllerBE == null)
            return;

        level.blockEntityChanged(controllerBE.worldPosition);

        BlockPos pos = controllerBE.getBlockPos();
        for (int y = 0; y < controllerBE.length; y++) {
            for (int z = 0; z < controllerBE.radius; z++) {
                for (int x = 0; x < controllerBE.radius; x++) {
                    level.updateNeighbourForOutputSignal(pos.offset(x, y, z), getBlockState().getBlock());
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();
        else if (!lastKnownPos.equals(worldPosition)) {
            onPositionChanged();
            return;
        }

        if (updateConnectivity)
            updateConnectivity();
    }

    @Override
    @Nullable
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.equals(controller);
    }

    private void onPositionChanged() {
        removeController(true);
        lastKnownPos = worldPosition;
    }

    @SuppressWarnings("unchecked")
    @Override
    @Nullable
    public ItemSiloBlockEntity getControllerBE() {
        if (isController())
            return this;
        return level.getBlockEntity(controller) instanceof ItemSiloBlockEntity silo ? silo : null;
    }

    private void forgetSiloInventory() {
        siloInventory = null;
        invalidateCapabilities();
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level.isClientSide())
            return;
        updateConnectivity = true;
        controller = null;
        radius = 1;
        length = 1;

        BlockState state = getBlockState();
        if (ItemSiloBlock.isVault(state)) {
            level.setBlock(worldPosition, state.setValue(ItemSiloBlock.LARGE, false),
                    Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        }

        forgetSiloInventory();
        setChanged();
        sendData();
    }

    @Override
    public void setController(BlockPos controller) {
        if (level.isClientSide() && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;
        this.controller = controller;
        forgetSiloInventory();
        setChanged();
        sendData();
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);

        BlockPos controllerBefore = controller;
        int prevSize = radius;
        int prevLength = length;

        updateConnectivity = view.getBooleanOr("Uninitialized", false);
        lastKnownPos = view.read("LastKnownPos", BlockPos.CODEC).orElse(null);
        controller = view.read("Controller", BlockPos.CODEC).orElse(null);

        if (isController()) {
            radius = view.getIntOr("Size", 1);
            length = view.getIntOr("Length", 1);
        }

        if (!clientPacket) {
            for (int slot = 0; slot < inventory.getContainerSize(); slot++)
                inventory.setItem(slot, ItemStack.EMPTY);
            for (StoredStack stored : view.childOrEmpty("Inventory").listOrEmpty("Items", StoredStack.CODEC))
                inventory.setItem(stored.slot(), stored.stack());
            return;
        }

        boolean changeOfController =
                controllerBefore == null ? controller != null : !controllerBefore.equals(controller);
        if (hasLevel() && (changeOfController || prevSize != radius || prevLength != length))
            level.setBlocksDirty(getBlockPos(), Blocks.AIR.defaultBlockState(), getBlockState());
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        if (updateConnectivity)
            view.putBoolean("Uninitialized", true);
        if (lastKnownPos != null)
            view.store("LastKnownPos", BlockPos.CODEC, lastKnownPos);
        if (isController()) {
            view.putInt("Size", radius);
            view.putInt("Length", length);
        } else {
            view.store("Controller", BlockPos.CODEC, controller);
        }

        super.write(view, clientPacket);

        if (!clientPacket) {
            view.putString("StorageType", "CombinedInv");
            ValueOutput slots = view.child("Inventory");
            slots.putInt("Size", inventory.getContainerSize());
            ValueOutput.TypedOutputList<StoredStack> items = slots.list("Items", StoredStack.CODEC);
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (!stack.isEmpty())
                    items.add(new StoredStack(slot, stack));
            }
        }
    }

    /**
     * The layout the original mod saves, whose slot numbers may be over the 255 of vanilla.
     */
    private record StoredStack(int slot, ItemStack stack) {
        static final Codec<StoredStack> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("Slot", 0).forGetter(StoredStack::slot),
                ItemStack.MAP_CODEC.forGetter(StoredStack::stack)
        ).apply(i, StoredStack::new));
    }

    public ItemStackHandler getInventoryOfBlock() {
        return inventory;
    }

    @Nullable
    public InventoryIdentifier getInvId() {
        // ensure the inventory is up to date first, which sets the ID
        getSiloInventory();
        ItemSiloBlockEntity controllerBE = getControllerBE();
        return controllerBE == null ? null : controllerBE.invId;
    }

    public void applyInventoryToBlock(ItemStackHandler handler) {
        // returns nothing for slots over its size
        for (int i = 0; i < inventory.getContainerSize(); i++)
            inventory.setItem(i, handler.getItem(i));
    }

    /**
     * @return the slots of all the blocks of the silo, or null when some of them aren't loaded
     */
    @Nullable
    SiloInventory getSiloInventory() {
        ItemSiloBlockEntity controllerBE = getControllerBE();
        if (controllerBE == null || controllerBE.isRemoved())
            return null;
        if (controllerBE.siloInventory == null)
            controllerBE.buildSiloInventory();
        return controllerBE.siloInventory;
    }

    private void buildSiloInventory() {
        ItemSiloBlockEntity[] parts = new ItemSiloBlockEntity[length * radius * radius];
        for (int yOffset = 0; yOffset < length; yOffset++) {
            for (int xOffset = 0; xOffset < radius; xOffset++) {
                for (int zOffset = 0; zOffset < radius; zOffset++) {
                    ItemSiloBlockEntity part = ConnectivityHandler.partAt(CCBlockEntityTypes.ITEM_SILO.get(), level,
                            worldPosition.offset(xOffset, yOffset, zOffset));
                    if (part == null)
                        return;
                    parts[yOffset * radius * radius + xOffset * radius + zOffset] = part;
                }
            }
        }
        siloInventory = new SiloInventory(parts);
        // build an identifier encompassing all component vaults
        invId = new InventoryIdentifier.Bounds(BoundingBox.fromCorners(worldPosition,
                worldPosition.offset(radius - 1, length - 1, radius - 1)));
    }

    public static int getMaxLength(int radius) {
        return radius * 3;
    }

    @Override
    public void preventConnectivityUpdate() {
        updateConnectivity = false;
    }

    @Override
    public void notifyMultiUpdated() {
        BlockState state = this.getBlockState();
        if (ItemSiloBlock.isVault(state)) { // safety
            level.setBlock(getBlockPos(), state.setValue(ItemSiloBlock.LARGE, radius > 2),
                    Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }
        forgetSiloInventory();
        setChanged();
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return getMainAxisOf(this);
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        if (longAxis == Direction.Axis.Y)
            return getMaxLength(width);
        return getMaxWidth();
    }

    @Override
    public int getMaxWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return length;
    }

    @Override
    public int getWidth() {
        return radius;
    }

    @Override
    public void setHeight(int height) {
        this.length = height;
    }

    @Override
    public void setWidth(int width) {
        this.radius = width;
    }

    @Override
    public boolean hasInventory() {
        return true;
    }

    @Override
    public void clearContent() {
        inventory.clearContent();
    }

    /**
     * The slots of the blocks of a silo one after the other.
     */
    static class SiloInventory implements ItemInventory, VersionedInventory {
        private final ItemSiloBlockEntity[] parts;
        private final int partSize;
        private final int id = idGenerator.getAndIncrement();
        private int version;

        SiloInventory(ItemSiloBlockEntity[] parts) {
            this.parts = parts;
            this.partSize = parts[0].inventory.getContainerSize();
        }

        @Override
        public int getContainerSize() {
            return partSize * parts.length;
        }

        @Override
        public ItemStack getItem(int slot) {
            if (slot < 0 || slot >= getContainerSize())
                return ItemStack.EMPTY;
            return parts[slot / partSize].inventory.getItem(slot % partSize);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot < 0 || slot >= getContainerSize())
                return;
            parts[slot / partSize].inventory.setItem(slot % partSize, stack);
        }

        @Override
        public void setChanged() {
            for (ItemSiloBlockEntity part : parts)
                part.level.blockEntityChanged(part.worldPosition);
            parts[0].updateComparators();
            version++;
        }

        @Override
        public int getVersion() {
            return version;
        }

        @Override
        public int getId() {
            return id;
        }
    }
}
