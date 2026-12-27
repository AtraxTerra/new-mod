package fr.atraxterra.copycats.entity;

import fr.atraxterra.copycats.registry.CopycatBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * A copycat with a single material, saved like the ones of Create
 */
public class SingleCopycatBlockEntity extends MaterialsBlockEntity {
    public SingleCopycatBlockEntity(final BlockPos pos, final BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return CopycatBlockEntities.COPYCAT.get();
    }

    @Override
    protected void writeSlots(final ValueOutput view, final Slot[] slots) {
        view.discard("Item");

        if (!slots[0].item().isEmpty()) {
            view.store("Item", ItemStack.CODEC, slots[0].item());
        }

        view.putBoolean("EnableCT", slots[0].connects());
        view.store("Material", BlockState.CODEC, slots[0].material());
    }

    @Override
    protected Slot @Nullable [] readSlots(final ValueInput view) {
        return view.read("Material", BlockState.CODEC)
                .map(material -> new Slot[]{new Slot(material, view.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY), view.getBooleanOr("EnableCT", true))})
                .orElse(null);
    }
}
