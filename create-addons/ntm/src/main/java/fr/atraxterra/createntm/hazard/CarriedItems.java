package fr.atraxterra.createntm.hazard;

import com.hbm.inventory.ContentFields;
import com.hbm.inventory.ItemContents;
import com.zurrtum.create.AllDataComponents;
import com.zurrtum.create.content.equipment.toolbox.ToolboxInventory;
import com.zurrtum.create.content.logistics.box.PackageItem;
import com.zurrtum.create.foundation.item.UncontainableBlockItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Cardboard stops no radiation: what a package or a toolbox of Create holds acts as if it was carried by hand. */
public final class CarriedItems {
    private CarriedItems() {
    }

    public static void register() {
        ItemContents.registerFamily(PackageItem.class,
            new ItemContents.Adapter(false, new ContentFields.Slots(AllDataComponents.PACKAGE_CONTENTS, true)));
        ItemContents.registerFamily(UncontainableBlockItem.class, new ItemContents.Adapter(false, new Toolbox()));
    }

    private static final class Toolbox extends ItemContents.Field {
        private Toolbox() {
            super(true);
        }

        @Override
        public boolean present(ItemInstance item) {
            ToolboxInventory inside = item.get(AllDataComponents.TOOLBOX_INVENTORY);
            return inside != null && !inside.isEmpty();
        }

        @Override
        public void visit(ItemInstance item, @Nullable ServerLevel level, ItemContents.Reader reader) {
            ToolboxInventory inside = item.get(AllDataComponents.TOOLBOX_INVENTORY);
            for (int slot = 0; slot < inside.getContainerSize(); slot++) {
                ItemStack stack = inside.getItem(slot);
                if (!stack.isEmpty()) {
                    reader.accept(stack, stack.getCount());
                }
            }
        }

        @Override
        public boolean rewrite(ItemStack item, ServerLevel level, ItemContents.Editor editor) {
            ToolboxInventory inside = item.get(AllDataComponents.TOOLBOX_INVENTORY);
            ToolboxInventory changed = null;
            for (int slot = 0; slot < inside.getContainerSize(); slot++) {
                ItemStack stack = inside.getItem(slot);
                if (!stack.isEmpty() && editor.selects(stack)) {
                    ItemStack edited = stack.copy();
                    if (editor.visit(edited)) {
                        if (changed == null) {
                            changed = copy(inside);
                        }
                        changed.setItem(slot, edited);
                    }
                }
            }
            if (changed != null) {
                item.set(AllDataComponents.TOOLBOX_INVENTORY, changed);
            }
            return changed != null;
        }

        /** Components are not to be written to: the item gets another one. */
        private static ToolboxInventory copy(ToolboxInventory from) {
            ToolboxInventory to = new ToolboxInventory(null);
            for (int slot = 0; slot < from.getContainerSize(); slot++) {
                to.setItem(slot, from.getItem(slot).copy());
            }
            for (int compartment = 0; compartment < from.filters.size(); compartment++) {
                to.filters.set(compartment, from.filters.get(compartment).copy());
            }
            return to;
        }
    }
}
