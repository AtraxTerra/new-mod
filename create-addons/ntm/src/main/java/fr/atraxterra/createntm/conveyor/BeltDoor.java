package fr.atraxterra.createntm.conveyor;

import com.hbm.api.conveyor.ConveyorInputHandler;
import com.hbm.api.conveyor.ConveyorItem;
import com.hbm.entity.item.MovingItemEntity;
import com.zurrtum.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/**
 * Where a conveyor of NTM ends on a belt, a depot, a basin, a chute... of Create: items go in as they would
 * from a belt, and wait at the end of the conveyor while there is no room.
 */
public record BeltDoor(DirectBeltInputBehaviour input) implements ConveyorInputHandler {
    /** Stacks which may wait at one place: NTM blows a conveyor up when too many of them gather. */
    private static final int WAITING = 6;

    public static @Nullable BeltDoor of(@Nullable BlockEntity entity) {
        DirectBeltInputBehaviour input = entity instanceof SmartBlockEntity smart ? smart.getBehaviour(DirectBeltInputBehaviour.TYPE) : null;
        return input == null ? null : new BeltDoor(input);
    }

    @Override
    public boolean canItemEnter(Level level, BlockPos pos, @Nullable Direction side, ConveyorItem rider) {
        return this.put(rider.getItemStack(), side, true).isEmpty();
    }

    @Override
    public void onItemEnter(Level level, BlockPos pos, @Nullable Direction side, ConveyorItem rider) {
        this.put(rider.getItemStack(), side, false);
    }

    /** What an item does when it comes to the end of its conveyor. */
    public void bring(MovingItemEntity rider, @Nullable Direction side) {
        ItemStack stack = rider.getItemStack();
        ItemStack left = this.put(stack, side, false);
        if (left.isEmpty()) {
            rider.discard();
            return;
        }
        if (left.getCount() != stack.getCount()) {
            rider.setItemStack(left);
        }
        List<MovingItemEntity> queue = rider.level().getEntitiesOfClass(
            MovingItemEntity.class, rider.getBoundingBox().inflate(0.25), other -> other != rider && !other.isRemoved()
        );
        for (MovingItemEntity other : queue) {
            ItemStack there = other.getItemStack();
            if (ItemStack.isSameItemSameComponents(there, left) && there.getCount() + left.getCount() <= there.getMaxStackSize()) {
                other.setItemStack(there.copyWithCount(there.getCount() + left.getCount()));
                rider.discard();
                return;
            }
        }
        if (queue.size() < WAITING) {
            rider.setPos(rider.xo, rider.yo, rider.zo);
        }
    }

    private ItemStack put(ItemStack stack, @Nullable Direction side, boolean simulate) {
        Direction way = side == null ? Direction.DOWN : side.getOpposite();
        return this.input.canInsertFromSide(way) ? this.input.handleInsertion(stack.copy(), way, simulate) : stack;
    }
}
