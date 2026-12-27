package fr.atraxterra.copycats.block;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.foundation.block.SlipperinessControlBlock;
import fr.atraxterra.copycats.entity.CopycatMaterials;
import fr.atraxterra.copycats.entity.MaterialsBlockEntity;
import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * What the copycats answer to the game and to the players, whatever block of vanilla they are based on
 */
public final class CopycatLogic {

    private CopycatLogic() {
    }

    private static @Nullable MaterialsBlockEntity materials(final BlockGetter level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof final MaterialsBlockEntity materials ? materials : null;
    }

    /**
     * @return the slot of the part which is the nearest to where someone clicked
     */
    public static int slotAt(final Geometry geometry, final BlockPos pos, final Vec3 location, final Direction face) {
        // just below the side which was clicked
        final double x = (location.x - pos.getX()) * 16 - face.getStepX() * 0.5;
        final double y = (location.y - pos.getY()) * 16 - face.getStepY() * 0.5;
        final double z = (location.z - pos.getZ()) * 16 - face.getStepZ() * 0.5;
        int slot = 0;
        double nearest = Double.MAX_VALUE;

        for (final Part part : geometry.parts()) {
            for (final Box box : part.boxes()) {
                final double distance = box.distanceToSqr(x, y, z);

                if (distance < nearest) {
                    nearest = distance;
                    slot = part.slot();
                }
            }
        }

        return slot;
    }

    /**
     * @return the block an item makes a copycat look like, by the rules of Create, null if it can not be used for that
     */
    public static @Nullable BlockState material(final @Nullable Level level, final BlockPos pos, final ItemStack stack, final @Nullable Direction face) {
        if (!(stack.getItem() instanceof final BlockItem item) || item.getBlock() instanceof Copycat) {
            return null;
        }

        return AllBlocks.COPYCAT_STEP.getAcceptedBlockState(level, pos, stack, face);
    }

    /**
     * A block in hand gives its look to the part which is clicked, or turns it if the part already looks like it
     */
    public static InteractionResult useItemOn(final Copycat copycat, final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final @Nullable Player player, final InteractionHand hand, final BlockHitResult hit) {
        final MaterialsBlockEntity materials = materials(level, pos);

        if (materials == null || player == null || !player.mayBuild()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        final BlockState material = material(level, pos, stack, hit.getDirection());

        if (material == null) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        final int slot = copycat.slotAt(state, pos, hit.getLocation(), hit.getDirection());

        if (materials.material(slot).is(material.getBlock())) {
            final BlockState turned = MaterialsBlockEntity.cycled(materials.material(slot));

            if (turned == null) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }

            if (!level.isClientSide()) {
                materials.set(slot, turned, materials.item(slot));
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75F, 0.95F);
            }

            return InteractionResult.SUCCESS;
        }

        if (materials.isPaid(slot)) {
            // the wrench gives the first one back
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide()) {
            materials.apply(slot, material, stack, player.isCreative());
            level.playSound(null, pos, material.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1, 0.75F);
        }

        return InteractionResult.SUCCESS;
    }

    /**
     * Sneaking with empty hands, a click connects the textures of a part to the ones around, or stops that
     */
    public static InteractionResult useWithoutItem(final Copycat copycat, final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
        final MaterialsBlockEntity materials = materials(level, pos);

        if (materials == null || !player.mayBuild() || !player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) {
            return InteractionResult.PASS;
        }

        final int slot = copycat.slotAt(state, pos, hit.getLocation(), hit.getDirection());

        if (!materials.hasMaterial(slot)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            materials.setConnects(slot, !materials.connects(slot));
            player.sendOverlayMessage(Component.translatable(materials.connects(slot) ? "copycats.connected_textures.on" : "copycats.connected_textures.off"));
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.75F, 0.95F);
        }

        return InteractionResult.SUCCESS;
    }

    /**
     * What was added to a copycat takes the block in the other hand, or else looks like the rest of it
     */
    public static void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity placer) {
        final MaterialsBlockEntity materials = materials(level, pos);

        if (materials == null || level.isClientSide()) {
            return;
        }

        final List<Integer> added = materials.takeAdded();
        final ItemStack offhand = placer == null ? ItemStack.EMPTY : placer.getItemInHand(InteractionHand.OFF_HAND);
        final BlockState material = placer == null ? null : material(level, pos, offhand, Direction.orderedByNearest(placer)[0]);

        if (material == null) {
            materials.inherit(added);
            return;
        }

        for (final int slot : added) {
            // the first part takes the item, the others get the same material with it
            materials.apply(slot, material, offhand, placer instanceof final Player player && player.isCreative());
        }
    }

    /**
     * The wrench takes the material of the part which is clicked away
     */
    public static InteractionResult onWrenched(final Copycat copycat, final BlockState state, final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos pos = context.getClickedPos();
        final MaterialsBlockEntity materials = materials(level, pos);

        if (materials == null) {
            return InteractionResult.PASS;
        }

        final int slot = copycat.slotAt(state, pos, context.getClickLocation(), context.getClickedFace());

        if (!materials.hasMaterial(slot)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
            give(context, materials.remove(slot));
        }

        return InteractionResult.SUCCESS;
    }

    /**
     * Sneaking, the wrench takes the part which is clicked away.
     *
     * @return false if it is the last one: then the whole block has to be removed
     */
    public static boolean removePart(final Copycat copycat, final BlockState state, final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos pos = context.getClickedPos();
        final int slot = copycat.slotAt(state, pos, context.getClickLocation(), context.getClickedFace());
        final BlockState rest = copycat.without(state, slot);

        if (level.isClientSide()) {
            return rest != null;
        }

        final MaterialsBlockEntity materials = materials(level, pos);

        if (rest == null) {
            if (materials != null) {
                for (int i = 0; i < copycat.slots().size(); i++) {
                    give(context, materials.remove(i));
                }
            }

            return false;
        }

        if (materials != null) {
            give(context, materials.remove(slot));
        }

        removeItem(copycat, rest, context);
        return true;
    }

    /**
     * Gives back what a copycat has more than what remains of it
     */
    public static InteractionResult removeItem(final Copycat copycat, final BlockState rest, final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos pos = context.getClickedPos();
        final BlockState state = level.getBlockState(pos);

        if (!level.isClientSide()) {
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
            give(context, new ItemStack(copycat.self(), copycat.itemCount(state) - copycat.itemCount(rest)));
            level.setBlockAndUpdate(pos, rest);
            IWrenchable.playRemoveSound(level, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static void give(final UseOnContext context, final ItemStack stack) {
        final Player player = context.getPlayer();

        if (stack.isEmpty() || player != null && player.isCreative()) {
            return;
        }

        if (player == null) {
            Block.popResource(context.getLevel(), context.getClickedPos(), stack);
        } else {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    /**
     * Nothing drops in creative mode
     */
    public static void playerWillDestroy(final Level level, final BlockPos pos, final Player player) {
        final MaterialsBlockEntity materials = materials(level, pos);

        if (materials != null && player.isCreative()) {
            materials.clearItems();
        }
    }

    public static void fallOn(final Level level, final BlockPos pos, final Entity entity, final double distance) {
        final BlockState material = CopycatMaterials.main(level, pos);
        material.getBlock().fallOn(level, material, pos, entity, distance);
    }

    /**
     * A block is as hard as its weakest part
     */
    public static float destroyProgress(final BlockState state, final Player player, final BlockGetter level, final BlockPos pos) {
        final MaterialsBlockEntity materials = materials(level, pos);
        float progress = 0;

        if (materials != null) {
            for (final BlockState material : materials.visible()) {
                progress = Math.max(progress, material.getDestroyProgress(player, level, pos));
            }
        }

        return progress;
    }

    public static float resistance(final BlockState state, final BlockGetter level, final BlockPos pos) {
        final MaterialsBlockEntity materials = materials(level, pos);
        float resistance = Float.MAX_VALUE;

        if (materials != null) {
            for (final BlockState material : materials.visible()) {
                resistance = Math.min(resistance, material.getBlock().getExplosionResistance());
            }
        }

        return resistance == Float.MAX_VALUE ? state.getBlock().getExplosionResistance() : resistance;
    }

    public static float slipperiness(final LevelReader level, final BlockPos pos) {
        final BlockState material = CopycatMaterials.main(level, pos);
        return material.getBlock() instanceof final SlipperinessControlBlock block ? block.getSlipperiness(level, pos) : material.getBlock().getFriction();
    }

    /**
     * The light engine works on other threads, which can not look into a block entity: the light is kept next to the chunk
     */
    public static int light(final BlockGetter level, final BlockPos pos) {
        final AuxiliaryLightManager lights = level.getAuxLightManager(pos);

        if (lights != null) {
            return lights.getLightAt(pos);
        }

        final MaterialsBlockEntity materials = materials(level, pos);
        return materials == null ? 0 : materials.light();
    }

    /**
     * Picking a block picks the material of the part one looks at
     */
    public static ItemStack cloneItem(final Copycat copycat, final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData, final @Nullable Player player) {
        final MaterialsBlockEntity materials = materials(level, pos);

        if (materials != null) {
            BlockState material = materials.getMaterial();

            if (copycat.isMulti() && player != null) {
                final HitResult hit = player.pick(player.blockInteractionRange(), 1, false);

                if (hit instanceof final BlockHitResult block && block.getBlockPos().equals(pos)) {
                    material = materials.material(copycat.slotAt(state, pos, block.getLocation(), block.getDirection()));
                }
            }

            if (!CopycatMaterials.isNone(material)) {
                return material.getCloneItemStack(level, pos, includeData);
            }
        }

        return new ItemStack(copycat.self());
    }
}
