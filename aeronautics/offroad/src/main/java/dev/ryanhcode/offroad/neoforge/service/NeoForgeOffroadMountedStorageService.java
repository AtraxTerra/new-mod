package dev.ryanhcode.offroad.neoforge.service;

import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.Direction;
import com.zurrtum.create.api.contraption.storage.item.MountedItemStorageWrapper;
import com.zurrtum.create.content.contraptions.MountedStorageManager;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadBearingBlockEntity;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadAttachedStorage;
import dev.ryanhcode.offroad.service.OffroadMountedStorageService;
import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;

public class NeoForgeOffroadMountedStorageService implements OffroadMountedStorageService {

    @Override
    public <T extends MountedStorageManager & BoreheadAttachedStorage> T getSidedBoreheadContraptionMountedStorage() {
        return (T) new NeoforgeBoreheadBearingMountedStorage();
    }

    public static class NeoforgeBoreheadBearingMountedStorage extends MountedStorageManager implements BoreheadAttachedStorage {

        public WeakReference<BoreheadBearingBlockEntity> attachedBoreheadBearing = new WeakReference<>(null);

        private boolean insertAllowed;

        @Override
        public void initialize() {
            super.initialize();

            this.items = new NeoForgeBoreheadInvWrapper(this.items);
            this.allItems = this.items;
            if (this.fuelItems != null) {
                this.fuelItems = new NeoForgeBoreheadInvWrapper(this.fuelItems);
            }
        }

        @Override
        public void attachBlockEntity(final BoreheadBearingBlockEntity be) {
            this.attachedBoreheadBearing = new WeakReference<>(be);
        }

        @Override
        public void setInsertAllowed(final boolean insertionAllowed) {
            this.insertAllowed = insertionAllowed;
        }

        @Override
        public void invokeUnstall() {
            final BoreheadBearingBlockEntity bbe = this.attachedBoreheadBearing.get();
            if (bbe != null) {
                bbe.startUnstalling();
            }
        }

        class NeoForgeBoreheadInvWrapper extends MountedItemStorageWrapper {

            NeoForgeBoreheadInvWrapper(final MountedItemStorageWrapper wrapped) {
                super(wrapped.storages);
            }

            /**
             * @return the bearing that keeps what is in the storage, or null if nothing can be taken out
             */
            private @Nullable BoreheadBearingBlockEntity bearing() {
                return NeoforgeBoreheadBearingMountedStorage.this.attachedBoreheadBearing.get();
            }

            private int extracted(final int count) {
                if (count > 0) {
                    this.bearing().startUnstalling();
                }
                return count;
            }

            private ItemStack extracted(final ItemStack stack) {
                this.extracted(stack.getCount());
                return stack;
            }

            @Override
            public boolean canPlaceItem(final int slot, final ItemStack stack) {
                return NeoforgeBoreheadBearingMountedStorage.this.insertAllowed && super.canPlaceItem(slot, stack);
            }

            @Override
            public boolean canPlaceItemThroughFace(final int slot, final ItemStack stack, @Nullable final Direction side) {
                return NeoforgeBoreheadBearingMountedStorage.this.insertAllowed && super.canPlaceItemThroughFace(slot, stack, side);
            }

            @Override
            public boolean canTakeItemThroughFace(final int slot, final ItemStack stack, final Direction side) {
                return this.bearing() != null && super.canTakeItemThroughFace(slot, stack, side);
            }

            @Override
            public int insert(final ItemStack stack, final int maxAmount, @Nullable final Direction side) {
                return NeoforgeBoreheadBearingMountedStorage.this.insertAllowed ? super.insert(stack, maxAmount, side) : 0;
            }

            @Override
            public int extract(final ItemStack stack, final int maxAmount, @Nullable final Direction side) {
                return this.bearing() == null ? 0 : this.extracted(super.extract(stack, maxAmount, side));
            }

            @Override
            public ItemStack extract(final Predicate<ItemStack> predicate, final int maxAmount, @Nullable final Direction side) {
                return this.bearing() == null ? ItemStack.EMPTY : this.extracted(super.extract(predicate, maxAmount, side));
            }

            @Override
            public ItemStack preciseExtract(final Predicate<ItemStack> predicate, final int maxAmount, @Nullable final Direction side) {
                return this.bearing() == null ? ItemStack.EMPTY : this.extracted(super.preciseExtract(predicate, maxAmount, side));
            }

            @Override
            public int extractAll(final Predicate<ItemStack> predicate, final int maxAmount, @Nullable final Direction side) {
                return this.bearing() == null ? 0 : this.extracted(super.extractAll(predicate, maxAmount, side));
            }

            @Override
            public ItemStack removeItem(final int slot, final int amount) {
                return this.bearing() == null ? ItemStack.EMPTY : this.extracted(super.removeItem(slot, amount));
            }

            @Override
            public void setItem(final int slot, final ItemStack stack) {
                // This is how the item handlers of other mods take items out
                if (this.bearing() != null && stack.getCount() < this.getItem(slot).getCount()) {
                    this.bearing().startUnstalling();
                }
                super.setItem(slot, stack);
            }
        }
    }
}
