package fr.atraxterra.copycats.entity;

import fr.atraxterra.copycats.block.Copycat;
import fr.atraxterra.copycats.registry.CopycatBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * A copycat with a material for each of its parts
 */
public class MultiCopycatBlockEntity extends MaterialsBlockEntity {
    public MultiCopycatBlockEntity(final BlockPos pos, final BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return CopycatBlockEntities.MULTISTATE_COPYCAT.get();
    }

    private List<String> names() {
        return ((Copycat) this.getBlockState().getBlock()).slots();
    }

    @Override
    protected void writeSlots(final ValueOutput view, final Slot[] slots) {
        final List<String> names = this.names();
        final ValueOutput materials = view.child("material_data");

        for (int slot = 0; slot < slots.length; slot++) {
            final ValueOutput part = materials.child(names.get(slot));
            part.store("material", BlockState.CODEC, slots[slot].material());
            part.store("consumedItem", ItemStack.OPTIONAL_CODEC, slots[slot].item());
            part.putBoolean("enableCT", slots[slot].connects());
        }
    }

    @Override
    protected Slot @Nullable [] readSlots(final ValueInput view) {
        final Optional<ValueInput> materials = view.child("material_data");

        if (materials.isEmpty()) {
            return null;
        }

        return this.names().stream().map(name -> materials.get().child(name).map(part -> new Slot(
                part.read("material", BlockState.CODEC).orElseGet(CopycatMaterials::none),
                part.read("consumedItem", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY),
                part.getBooleanOr("enableCT", true)
        )).orElseGet(() -> new Slot(CopycatMaterials.none(), ItemStack.EMPTY, true))).toArray(Slot[]::new);
    }
}
