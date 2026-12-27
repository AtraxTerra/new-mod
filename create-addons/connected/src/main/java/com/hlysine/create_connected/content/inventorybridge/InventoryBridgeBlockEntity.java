package com.hlysine.create_connected.content.inventorybridge;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.inventoryaccessport.ForwardedInventory;
import com.hlysine.create_connected.registries.CCBlockEntityTypes;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.api.packager.InventoryIdentifier;
import com.zurrtum.create.catnip.math.BlockFace;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.filtering.ServerFilteringBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.filtering.ServerSidedFilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.hlysine.create_connected.content.inventorybridge.InventoryBridgeBlock.ATTACHED_NEGATIVE;
import static com.hlysine.create_connected.content.inventorybridge.InventoryBridgeBlock.ATTACHED_POSITIVE;

@EventBusSubscriber(modid = CreateConnected.MODID)
public class InventoryBridgeBlockEntity extends SmartBlockEntity {
    private BridgedInventory inventory;
    private boolean powered;

    ServerSidedFilteringBehaviour filters;
    public ServerFilteringBehaviour negativeFilter;
    public ServerFilteringBehaviour positiveFilter;

    public InventoryBridgeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inventory = createInventory();
    }

    private BridgedInventory createInventory() {
        return new BridgedInventory(
                new ForwardedInventory(this, () -> InventoryBridgeBlock.getNegativeTarget(getBlockState()),
                        stack -> isRoutedTo(negativeFilter, positiveFilter, stack)),
                new ForwardedInventory(this, () -> InventoryBridgeBlock.getPositiveTarget(getBlockState()),
                        stack -> isRoutedTo(positiveFilter, negativeFilter, stack))
        );
    }

    /**
     * A side without a filter takes anything, except what the filter of the other side asks for.
     */
    private static boolean isRoutedTo(ServerFilteringBehaviour side, ServerFilteringBehaviour otherSide, ItemStack stack) {
        if (!side.test(stack))
            return false;
        return !side.getFilter().isEmpty() || otherSide.getFilter().isEmpty() || !otherSide.test(stack);
    }

    @Override
    public void initialize() {
        super.initialize();
        updateConnectedInventory();
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, CCBlockEntityTypes.INVENTORY_BRIDGE.get(),
                (bridge, side) -> bridge.inventory);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(filters = new ServerSidedFilteringBehaviour(
                this,
                (facing, filter) -> {
                    if (facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
                        negativeFilter = filter;
                    } else {
                        positiveFilter = filter;
                    }
                    return filter;
                },
                facing -> facing.getAxis() == getBlockState().getValue(InventoryBridgeBlock.AXIS)
        ));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        // turned with a wrench
        filters.updateFilterPresence();
    }

    public boolean isAttachedNegative() {
        return inventory.negative().isAttached();
    }

    public boolean isAttachedPositive() {
        return inventory.positive().isAttached();
    }

    public @Nullable BlockState getNegativeAttachedBlock() {
        return isAttachedNegative() ? level.getBlockState(inventory.negative().getTargetPos()) : null;
    }

    public @Nullable BlockState getPositiveAttachedBlock() {
        return isAttachedPositive() ? level.getBlockState(inventory.positive().getTargetPos()) : null;
    }

    /**
     * The blocks next to this one aren't necessarily the same anymore.
     */
    public void forgetConnectedInventory() {
        inventory.negative().forget();
        inventory.positive().forget();
    }

    public void updateConnectedInventory() {
        if (level.isClientSide())
            return;
        boolean previouslyPowered = powered;
        powered = level.hasNeighborSignal(worldPosition);

        // a new one, because some blocks keep what they know of the one they found
        inventory = createInventory();
        inventory.setClosed(powered);
        invalidateCapabilities();

        if (powered != previouslyPowered)
            notifyUpdate();
        BlockState state = getBlockState()
                .setValue(ATTACHED_NEGATIVE, isAttachedNegative())
                .setValue(ATTACHED_POSITIVE, isAttachedPositive());
        if (state != getBlockState())
            level.setBlockAndUpdate(worldPosition, state);
    }

    @Nullable
    public InventoryIdentifier getInventoryId() {
        // best we can do is identify as one of the two connected inventory
        // not currently possible to completely dedupe inventory contents in stock networks
        ForwardedInventory negative = inventory.negative();
        if (!negative.isAttached())
            return null;
        return InventoryIdentifier.get(level, new BlockFace(negative.getTargetPos(), negative.getTargetSide()));
    }

    @Override
    protected void read(ValueInput view, boolean clientPacket) {
        super.read(view, clientPacket);
        powered = view.getBooleanOr("Powered", false);
        inventory.setClosed(powered);
    }

    @Override
    protected void write(ValueOutput view, boolean clientPacket) {
        super.write(view, clientPacket);
        view.putBoolean("Powered", powered);
    }
}
