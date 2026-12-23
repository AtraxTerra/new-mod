package dev.ryanhcode.offroad.neoforge.mixin_helpers;

import com.zurrtum.create.content.contraptions.Contraption;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadAttachedStorage;
import dev.ryanhcode.offroad.content.contraptions.borehead_contraption.BoreheadBearingContraption;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;

/**
 * Lets the borehead bearing continue when a player takes something out of its contraption
 */
public class WrappedWrappedMountedItemStorage implements Container {

    private final WeakReference<Contraption> associatedContraption;
    private final Container wrappedInv;

    public WrappedWrappedMountedItemStorage(final WeakReference<Contraption> associatedContraption, final Container wrappedInv) {
        this.associatedContraption = associatedContraption;
        this.wrappedInv = wrappedInv;
    }

    private ItemStack extracted(final ItemStack stack) {
        if (!stack.isEmpty()) {
            this.unstall();
        }
        return stack;
    }

    private void unstall() {
        if (this.associatedContraption.get() instanceof final BoreheadBearingContraption contraption) {
            ((BoreheadAttachedStorage) contraption.getStorage()).invokeUnstall();
        }
    }

    @Override
    public void setItem(final int slot, final ItemStack stack) {
        if (stack.isEmpty()) {
            this.unstall();
        }
        this.wrappedInv.setItem(slot, stack);
    }

    @Override
    public ItemStack removeItem(final int slot, final int amount) {
        return this.extracted(this.wrappedInv.removeItem(slot, amount));
    }

    @Override
    public ItemStack removeItemNoUpdate(final int slot) {
        return this.extracted(this.wrappedInv.removeItemNoUpdate(slot));
    }

    @Override
    public int getContainerSize() {
        return this.wrappedInv.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.wrappedInv.isEmpty();
    }

    @Override
    public ItemStack getItem(final int slot) {
        return this.wrappedInv.getItem(slot);
    }

    @Override
    public int getMaxStackSize() {
        return this.wrappedInv.getMaxStackSize();
    }

    @Override
    public int getMaxStackSize(final ItemStack stack) {
        return this.wrappedInv.getMaxStackSize(stack);
    }

    @Override
    public boolean canPlaceItem(final int slot, final ItemStack stack) {
        return this.wrappedInv.canPlaceItem(slot, stack);
    }

    @Override
    public void setChanged() {
        this.wrappedInv.setChanged();
    }

    @Override
    public boolean stillValid(final Player player) {
        return this.wrappedInv.stillValid(player);
    }

    @Override
    public void clearContent() {
        this.wrappedInv.clearContent();
    }
}
