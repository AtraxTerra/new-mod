package fr.atraxterra.copycats.block;

import com.zurrtum.create.content.decoration.copycat.CopycatBlockEntity;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement;
import com.zurrtum.create.foundation.block.AppearanceControlBlock;
import com.zurrtum.create.foundation.block.EnchantingControlBlock;
import com.zurrtum.create.foundation.block.IBE;
import com.zurrtum.create.foundation.block.ResistanceControlBlock;
import com.zurrtum.create.foundation.block.SlipperinessControlBlock;
import com.zurrtum.create.foundation.block.SoundControlBlock;
import fr.atraxterra.copycats.entity.CopycatMaterials;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Turn;
import fr.atraxterra.copycats.registry.CopycatBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A block which looks like others. Some have a single material, some have one for each of their parts.
 *
 * <p>It is an interface because the stairs, fences, walls, fence gates and trapdoors have to be the vanilla blocks as well.
 * What the game asks to a block itself is answered in {@link CopycatLogic}.
 */
public interface Copycat extends IBlockExtension, IBE<CopycatBlockEntity>, IWrenchable, SpecialBlockItemRequirement,
        SoundControlBlock, SlipperinessControlBlock, ResistanceControlBlock, EnchantingControlBlock, AppearanceControlBlock {
    List<String> SINGLE = List.of("");

    /**
     * @return the shape of a state of this block
     */
    Geometry geometry(BlockState state);

    /**
     * @return the names of the materials in the block entity, in the order of {@link Part#slot}
     */
    default List<String> slots() {
        return SINGLE;
    }

    default boolean isMulti() {
        return this.slots().size() > 1;
    }

    /**
     * @return how many items of this block it takes to build a state
     */
    default int itemCount(final BlockState state) {
        return 1;
    }

    /**
     * @return how many items of this block a part of a state is made of
     */
    default int itemCount(final BlockState state, final int slot) {
        return this.itemCount(state);
    }

    /**
     * @return the state without one of its parts, null if nothing would remain
     */
    default @Nullable BlockState without(final BlockState state, final int slot) {
        return null;
    }

    /**
     * @param state the block after a turn
     * @return the slot in which each part was before the turn
     */
    default int[] slotsBefore(final BlockState state, final Turn turn) {
        return new int[]{0};
    }

    /**
     * @return the slot of the part someone looks at
     */
    default int slotAt(final BlockState state, final BlockPos pos, final Vec3 location, final Direction face) {
        return CopycatLogic.slotAt(this.geometry(state), pos, location, face);
    }

    // block entity

    @Override
    default Class<CopycatBlockEntity> getBlockEntityClass() {
        return CopycatBlockEntity.class;
    }

    @Override
    default BlockEntityType<? extends CopycatBlockEntity> getBlockEntityType() {
        return this.isMulti() ? CopycatBlockEntities.MULTISTATE_COPYCAT.get() : CopycatBlockEntities.COPYCAT.get();
    }

    @Override
    default <S extends BlockEntity> @Nullable BlockEntityTicker<S> getTicker(final Level level, final BlockState state, final BlockEntityType<S> type) {
        return null;
    }

    // schematics

    @Override
    default ItemRequirement getRequiredItems(final BlockState state, final @Nullable BlockEntity blockEntity) {
        return new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, new ItemStack(state.getBlock(), this.itemCount(state)));
    }

    // wrench

    @Override
    default InteractionResult onWrenched(final BlockState state, final UseOnContext context) {
        return CopycatLogic.onWrenched(this, state, context);
    }

    @Override
    default InteractionResult onSneakWrenched(final BlockState state, final UseOnContext context) {
        return CopycatLogic.removePart(this, state, context) ? InteractionResult.SUCCESS : IWrenchable.super.onSneakWrenched(state, context);
    }

    // what depends on the material

    @Override
    default SoundType getSoundGroup(final LevelReader level, final BlockPos pos) {
        return CopycatMaterials.main(level, pos).getSoundType();
    }

    @Override
    default float getSlipperiness(final LevelReader level, final BlockPos pos) {
        return CopycatLogic.slipperiness(level, pos);
    }

    @Override
    default float getResistance(final BlockGetter level, final BlockPos pos) {
        return CopycatLogic.resistance(this.self().defaultBlockState(), level, pos);
    }

    @Override
    default BlockState getEnchantmentPowerProvider(final Level level, final BlockPos pos) {
        return CopycatMaterials.main(level, pos);
    }

    @Override
    default boolean hasDynamicLightEmission(final BlockState state) {
        return true;
    }

    @Override
    default int getLightEmission(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return CopycatLogic.light(level, pos);
    }

    @Override
    default ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData, final Player player) {
        return CopycatLogic.cloneItem(this, level, pos, state, includeData, player);
    }

    // neighbours

    @Override
    default BlockState getAppearance(final BlockState state, final BlockAndLightGetter level, final BlockPos pos, final Direction side, final @Nullable BlockState queryState, final @Nullable BlockPos queryPos) {
        return Surroundings.appearance(state, level, pos, queryPos);
    }

    @Override
    default boolean hidesNeighborFace(final BlockGetter level, final BlockPos pos, final BlockState state, final BlockState neighborState, final Direction side) {
        return Surroundings.hides(level, pos, state, neighborState, side);
    }

    default Block self() {
        return (Block) this;
    }
}
