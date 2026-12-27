package com.hlysine.create_connected.content.inventoryaccessport;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.registries.CCBlockEntityTypes;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.api.packager.InventoryIdentifier;
import com.zurrtum.create.catnip.math.BlockFace;
import com.zurrtum.create.content.redstone.DirectedDirectionalBlock;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.BlockPos;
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

import static com.hlysine.create_connected.content.inventoryaccessport.InventoryAccessPortBlock.ATTACHED;

@EventBusSubscriber(modid = CreateConnected.MODID)
public class InventoryAccessPortBlockEntity extends SmartBlockEntity {
    private ForwardedInventory inventory;
    private boolean powered;

    public InventoryAccessPortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inventory = createInventory();
    }

    private ForwardedInventory createInventory() {
        return new ForwardedInventory(this, () -> DirectedDirectionalBlock.getTargetDirection(getBlockState()), stack -> true);
    }

    @Override
    public void initialize() {
        super.initialize();
        updateConnectedInventory();
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, CCBlockEntityTypes.INVENTORY_ACCESS_PORT.get(),
                (port, side) -> port.inventory);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
    }

    public boolean isAttached() {
        return inventory.isAttached();
    }

    public @Nullable BlockState getAttachedBlock() {
        return isAttached() ? level.getBlockState(inventory.getTargetPos()) : null;
    }

    /**
     * The block next to this one isn't necessarily the same anymore.
     */
    public void forgetConnectedInventory() {
        inventory.forget();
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
        if (isAttached() != getBlockState().getValue(ATTACHED))
            level.setBlockAndUpdate(worldPosition, getBlockState().cycle(ATTACHED));
    }

    @Nullable
    public InventoryIdentifier getInventoryId() {
        if (!isAttached())
            return null;
        return InventoryIdentifier.get(level, new BlockFace(inventory.getTargetPos(), inventory.getTargetSide()));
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
