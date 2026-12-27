package fr.atraxterra.copycats.entity;

import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.catnip.levelWrappers.SchematicLevelAccessor;
import com.zurrtum.create.catnip.levelWrappers.WrappedLevel;
import com.zurrtum.create.content.contraptions.StructureTransform;
import com.zurrtum.create.content.decoration.copycat.CopycatBlockEntity;
import com.zurrtum.create.content.redstone.RoseQuartzLampBlock;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement;
import fr.atraxterra.copycats.block.Copycat;
import fr.atraxterra.copycats.block.CopycatLogic;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Turn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Keeps the materials of a copycat. The one it inherits from Create is not used: it only makes this one known to Create as a copycat.
 *
 * <p>An item is used for each different material, not for each part. It is kept with the first part which has the material.
 */
public abstract class MaterialsBlockEntity extends CopycatBlockEntity implements CopycatMaterials {
    protected record Slot(BlockState material, ItemStack item, boolean connects) {
    }

    private final Slot[] slots;
    /**
     * The parts which were added to the block and still have to get their material
     */
    private final Set<Integer> added = new HashSet<>();

    protected MaterialsBlockEntity(final BlockPos pos, final BlockState state) {
        super(pos, state);
        this.slots = new Slot[this.copycat().slots().size()];
        Arrays.fill(this.slots, new Slot(CopycatMaterials.none(), ItemStack.EMPTY, true));
        this.parts().forEach(part -> this.added.add(part.slot()));
    }

    private Copycat copycat() {
        return (Copycat) this.getBlockState().getBlock();
    }

    private List<Part> parts() {
        return this.copycat().geometry(this.getBlockState()).parts();
    }

    // materials

    @Override
    public boolean fits(final Copycat copycat) {
        return this.getBlockState().getBlock() == copycat;
    }

    @Override
    public int count() {
        return this.slots.length;
    }

    @Override
    public BlockState material(final int slot) {
        return this.slots[slot].material();
    }

    @Override
    public ItemStack item(final int slot) {
        return this.slots[slot].item();
    }

    @Override
    public boolean connects(final int slot) {
        return this.slots[slot].connects();
    }

    @Override
    public void set(final int slot, final BlockState material, final ItemStack item) {
        this.change(slot, new Slot(material, item, this.connects(slot)));
    }

    @Override
    public void setConnects(final int slot, final boolean connects) {
        this.change(slot, new Slot(this.material(slot), this.item(slot), connects));
    }

    private void change(final int slot, final Slot changed) {
        this.slots[slot] = changed;
        this.changed();
        this.notifyUpdate();
    }

    /**
     * The materials of the parts the block has, {@link CopycatMaterials#none} for the ones without
     */
    public List<BlockState> visible() {
        return this.parts().stream().map(part -> this.material(part.slot())).toList();
    }

    private @Nullable Integer other(final int slot, final BlockState material, final boolean withItem) {
        for (final Part part : this.parts()) {
            final int other = part.slot();

            if (other != slot && this.material(other).is(material.getBlock()) && this.item(other).isEmpty() != withItem) {
                return other;
            }
        }

        return null;
    }

    /**
     * Whether an item was used for the material of a part. If not, it comes from a structure, and nothing is lost by replacing it
     */
    public boolean isPaid(final int slot) {
        return this.hasMaterial(slot) && (!this.item(slot).isEmpty() || this.other(slot, this.material(slot), true) != null);
    }

    /**
     * Gives a material to a part, for an item, unless another part has the same one
     */
    public void apply(final int slot, final BlockState material, final ItemStack stack, final boolean creative) {
        if (this.isPaid(slot)) {
            return;
        }

        if (this.other(slot, material, true) != null) {
            this.set(slot, this.like(slot, material), ItemStack.EMPTY);
            return;
        }

        this.set(slot, this.like(slot, material), stack.copyWithCount(1));

        if (!creative) {
            stack.shrink(1);
        }
    }

    /**
     * The material turned like in a neighbour which is the same copycat
     */
    private BlockState like(final int slot, final BlockState material) {
        for (final Direction side : Iterate.directions) {
            final BlockPos neighbour = this.worldPosition.relative(side);

            if (this.level != null && this.level.getBlockState(neighbour) == this.getBlockState()
                    && this.level.getBlockEntity(neighbour) instanceof final MaterialsBlockEntity other && other.material(slot).is(material.getBlock())) {
                return other.material(slot);
            }
        }

        return material;
    }

    /**
     * Gives the material of the other parts to the new ones, if they all have the same
     */
    public void inherit(final List<Integer> added) {
        final List<Slot> others = this.parts().stream().filter(part -> !added.contains(part.slot())).map(part -> this.slots[part.slot()]).toList();

        if (others.isEmpty() || others.stream().anyMatch(other -> other.material() != others.getFirst().material())) {
            return;
        }

        for (final int slot : added) {
            this.change(slot, new Slot(others.getFirst().material(), ItemStack.EMPTY, others.getFirst().connects()));
        }
    }

    /**
     * Takes the material of a part away.
     *
     * @return the item which was used for it. Empty while another part still has the material
     */
    public ItemStack remove(final int slot) {
        final BlockState material = this.material(slot);
        final ItemStack item = this.item(slot);
        final Integer heir = item.isEmpty() ? null : this.other(slot, material, false);

        if (heir != null) {
            this.slots[heir] = new Slot(this.material(heir), item, this.connects(heir));
        }

        this.set(slot, CopycatMaterials.none(), ItemStack.EMPTY);
        return heir == null ? item : ItemStack.EMPTY;
    }

    public void clearItems() {
        for (int slot = 0; slot < this.slots.length; slot++) {
            this.slots[slot] = new Slot(this.material(slot), ItemStack.EMPTY, this.connects(slot));
        }

        this.setChanged();
    }

    /**
     * The next way to turn a block, null if there is only one
     */
    public static @Nullable BlockState cycled(final BlockState material) {
        if (material.hasProperty(TrapDoorBlock.HALF) && material.getValueOrElse(TrapDoorBlock.OPEN, false)) {
            return material.cycle(TrapDoorBlock.HALF);
        } else if (material.hasProperty(BlockStateProperties.FACING)) {
            return material.cycle(BlockStateProperties.FACING);
        } else if (material.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return material.setValue(BlockStateProperties.HORIZONTAL_FACING, material.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise());
        } else if (material.hasProperty(BlockStateProperties.AXIS)) {
            return material.cycle(BlockStateProperties.AXIS);
        } else if (material.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
            return material.cycle(BlockStateProperties.HORIZONTAL_AXIS);
        } else if (material.hasProperty(BlockStateProperties.LIT)) {
            return material.cycle(BlockStateProperties.LIT);
        } else if (material.hasProperty(RoseQuartzLampBlock.POWERING)) {
            return material.cycle(RoseQuartzLampBlock.POWERING);
        }

        return null;
    }

    // parts

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(final BlockState state) {
        final List<Integer> before = this.parts().stream().map(Part::slot).toList();
        super.setBlockState(state);
        this.parts().stream().map(Part::slot).filter(slot -> !before.contains(slot)).forEach(this.added::add);
        this.changed();
    }

    /**
     * @return the slots of the parts which were added since the last time and have no material yet
     */
    public List<Integer> takeAdded() {
        final List<Integer> added = this.parts().stream().map(Part::slot).filter(slot -> this.added.contains(slot) && !this.hasMaterial(slot)).toList();
        this.added.clear();
        return added;
    }

    // the rest of Create sees a copycat with a single material

    @Override
    public BlockState getMaterial() {
        for (final BlockState material : this.visible()) {
            if (!CopycatMaterials.isNone(material)) {
                return material;
            }
        }

        return CopycatMaterials.none();
    }

    @Override
    public void setMaterial(final BlockState material) {
        for (int slot = 0; slot < this.slots.length; slot++) {
            this.set(slot, material, this.item(slot));
        }
    }

    @Override
    public boolean cycleMaterial() {
        boolean turned = false;

        for (int slot = 0; slot < this.slots.length; slot++) {
            final BlockState next = cycled(this.material(slot));

            if (next != null) {
                this.set(slot, next, this.item(slot));
                turned = true;
            }
        }

        return turned;
    }

    @Override
    public ItemStack getConsumedItem() {
        for (final Slot slot : this.slots) {
            if (!slot.item().isEmpty()) {
                return slot.item();
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public void setConsumedItem(final ItemStack stack) {
        this.clearItems();
        final List<Part> parts = this.parts();
        final int slot = parts.isEmpty() ? 0 : parts.getFirst().slot();
        this.slots[slot] = new Slot(this.material(slot), stack.copyWithCount(1), this.connects(slot));
    }

    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        super.preRemoveSideEffects(pos, state);

        for (final Slot slot : this.slots) {
            if (this.level != null) {
                Block.popResource(this.level, pos, slot.item());
            }
        }

        this.clearItems();
    }

    @Override
    public void clearContent() {
        Arrays.fill(this.slots, new Slot(CopycatMaterials.none(), ItemStack.EMPTY, true));
        this.changed();
        this.setChanged();
    }

    /**
     * An item for each of the materials, also for the ones which came without: a schematic is no way to get a block for free
     */
    @Override
    public ItemRequirement getRequiredItems(final BlockState state) {
        final List<ItemStack> items = new ArrayList<>();
        final Set<Block> paid = new HashSet<>();

        for (final Slot slot : this.slots) {
            if (!slot.item().isEmpty()) {
                items.add(slot.item());
                paid.add(slot.material().getBlock());
            }
        }

        for (final Slot slot : this.slots) {
            if (!CopycatMaterials.isNone(slot.material()) && paid.add(slot.material().getBlock())) {
                items.add(new ItemStack(slot.material().getBlock()));
            }
        }

        return items.isEmpty() ? ItemRequirement.NONE : new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, items);
    }

    // turning. The state is already turned, the materials still have to follow their parts

    @Override
    public void transform(final BlockEntity blockEntity, final StructureTransform transform) {
        this.turn(Turn.of(transform), transform::apply);
    }

    @Override
    public void applyStructureRotation(final Mirror mirror, final Rotation rotation) {
        // Create turns the block entities of its schematics by itself
        if (!(this.level instanceof SchematicLevelAccessor)) {
            this.turn(Turn.of(side -> rotation.rotate(mirror.mirror(side))), material -> material.mirror(mirror).rotate(rotation));
        }
    }

    public void turn(final Turn turn, final UnaryOperator<BlockState> materials) {
        if (turn.equals(Turn.NONE)) {
            return;
        }

        final Slot[] before = this.slots.clone();
        final int[] origins = this.copycat().slotsBefore(this.getBlockState(), turn);

        for (int slot = 0; slot < this.slots.length; slot++) {
            final Slot origin = before[origins[slot]];
            this.slots[slot] = new Slot(materials.apply(origin.material()), origin.item(), origin.connects());
        }

        this.changed();
        this.notifyUpdate();
    }

    // light

    /**
     * The light of the brightest part
     */
    @SuppressWarnings("deprecation")
    public int light() {
        int light = 0;

        for (final BlockState material : this.visible()) {
            light = Math.max(light, material.getLightEmission());
        }

        return light;
    }

    private void changed() {
        // the other levels are only pictures of the real one: they must not change its light
        if (this.level != null && !(this.level instanceof WrappedLevel)) {
            final AuxiliaryLightManager lights = this.level.getAuxLightManager(this.worldPosition);

            if (lights != null) {
                lights.setLightAt(this.worldPosition, this.light());
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.changed();
    }

    // saving

    @Override
    public void writeSafe(final ValueOutput view) {
        super.writeSafe(view);
        this.writeSlots(view, Arrays.stream(this.slots).map(slot -> new Slot(slot.material(), slot.item().isEmpty() ? ItemStack.EMPTY : new ItemStack(slot.item().getItem()), slot.connects())).toArray(Slot[]::new));
    }

    @Override
    protected void write(final ValueOutput view, final ItemStack stack, final BlockState material) {
        this.writeSlots(view, this.slots);
    }

    @Override
    protected void read(final ValueInput view, final boolean clientPacket) {
        super.read(view, clientPacket);
        // forgets what Create has read: the item would drop twice
        super.clearContent();
        final Slot[] read = this.readSlots(view);

        if (read == null) {
            return;
        }

        this.added.clear();
        boolean changed = false;

        for (int slot = 0; slot < this.slots.length; slot++) {
            final Slot checked = clientPacket ? read[slot] : this.checked(read[slot]);
            changed |= checked.material() != this.material(slot) || checked.connects() != this.connects(slot);
            this.slots[slot] = checked;
        }

        this.changed();

        if (clientPacket && changed && this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /**
     * What is loaded can come from a schematic someone wrote by hand: only what could have been done in the game is kept
     */
    private Slot checked(final Slot slot) {
        final BlockState allowed = CopycatLogic.material(this.level, this.worldPosition, new ItemStack(slot.material().getBlock()), null);

        if (allowed == null) {
            return new Slot(CopycatMaterials.none(), ItemStack.EMPTY, slot.connects());
        }

        final BlockState paid = CopycatLogic.material(this.level, this.worldPosition, slot.item(), null);
        return new Slot(slot.material(), paid != null && slot.material().is(paid.getBlock()) ? slot.item().copyWithCount(1) : ItemStack.EMPTY, slot.connects());
    }

    protected abstract void writeSlots(ValueOutput view, Slot[] slots);

    /**
     * @return null if there is nothing about materials
     */
    protected abstract Slot @Nullable [] readSlots(ValueInput view);
}
