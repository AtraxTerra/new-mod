package dev.qwxon.tracks.content.blocks.sable_track;

import com.zurrtum.create.AllItemTags;
import com.zurrtum.create.content.kinetics.base.HorizontalKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import dev.qwxon.tracks.index.TracksBlockEntityTypes;
import dev.ryanhcode.sable.api.block.BlockSubLevelCollisionShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Carries a drive wheel or a suspension wheel. Mounts side by side with the same facing share one track.
 */
public class SableTrackBlock extends HorizontalKineticBlock implements IBE<SableTrackBlockEntity>, BlockSubLevelCollisionShape {
    public static final BooleanProperty HIDDEN = BooleanProperty.create("hidden");
    public static final BooleanProperty SUSPENSION_MODEL = BooleanProperty.create("suspension_model");
    /** what can still be clicked when the mount is hidden */
    private static final VoxelShape HIDDEN_SELECTION_SHAPE = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);

    public SableTrackBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(HIDDEN, false).setValue(SUSPENSION_MODEL, false));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HIDDEN, SUSPENSION_MODEL);
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction preferred = this.getPreferredHorizontalFacing(context);
        final boolean crouching = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        if (preferred == null || crouching) {
            final Direction direction = context.getHorizontalDirection();
            return this.defaultBlockState().setValue(HORIZONTAL_FACING, crouching ? direction : direction.getOpposite());
        }
        return this.defaultBlockState().setValue(HORIZONTAL_FACING, preferred.getOpposite());
    }

    @Override
    public boolean hasShaftTowards(final LevelReader world, final BlockPos pos, final BlockState state, final Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public Direction.Axis getRotationAxis(final BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    protected InteractionResult useItemOn(final ItemStack heldItem, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (player.isShiftKeyDown() && hitResult.getDirection() == Direction.UP) {
            this.toggleHidden(state, level, pos);
            return InteractionResult.SUCCESS;
        }

        if (player.isShiftKeyDown() && hitResult.getDirection() == state.getValue(HORIZONTAL_FACING)) {
            this.toggleSuspension(level, pos);
            return InteractionResult.SUCCESS;
        }

        final DyeColor dye = AllItemTags.getDyeColor(heldItem);
        if (dye != null && level.getBlockEntity(pos) instanceof final SableTrackBlockEntity mount) {
            if (!level.isClientSide() && mount.applyBeltColorToConnectedTrack(dye)) {
                heldItem.consume(1, player);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.PLAYERS, 0.8F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }

        if (heldItem.is(Items.WATER_BUCKET) && level.getBlockEntity(pos) instanceof final SableTrackBlockEntity mount && mount.isConnectedTrackDyed()) {
            if (!level.isClientSide()) {
                mount.applyBeltColorToConnectedTrack(null);
                if (!player.hasInfiniteMaterials()) {
                    heldItem.shrink(1);
                    player.getInventory().placeItemBackInInventory(new ItemStack(Items.BUCKET));
                }
                level.playSound(null, pos, SoundEvents.AXOLOTL_SPLASH, SoundSource.PLAYERS, 0.8F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }

        if (!heldItem.isEmpty() && SableTrackPart.fromStack(heldItem) == SableTrackPart.NONE) {
            return super.useItemOn(heldItem, state, level, pos, player, hand, hitResult);
        }

        return this.onBlockEntityUseItemOn(level, pos, mount -> {
            final ItemStack previous = mount.getHeldItem();
            if (heldItem.isEmpty() && previous.isEmpty()) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }

            if (!level.isClientSide()) {
                final SoundEvent sound = heldItem.isEmpty() ? SoundEvents.ITEM_PICKUP : SoundEvents.ITEM_FRAME_ADD_ITEM;
                mount.setHeldItem(heldItem.isEmpty() ? ItemStack.EMPTY : heldItem.copyWithCount(1));
                heldItem.consume(1, player);
                player.getInventory().placeItemBackInInventory(previous.copy());
                level.playSound(null, pos, sound, SoundSource.PLAYERS, 0.75F, 0.8F + level.getRandom().nextFloat() * 0.4F);
            }
            return InteractionResult.SUCCESS;
        });
    }

    @Override
    public InteractionResult onSneakWrenched(final BlockState state, final UseOnContext context) {
        if (context.getClickedFace() == Direction.UP) {
            this.toggleHidden(state, context.getLevel(), context.getClickedPos());
            return InteractionResult.SUCCESS;
        } else if (context.getClickedFace() == state.getValue(HORIZONTAL_FACING)) {
            this.toggleSuspension(context.getLevel(), context.getClickedPos());
            return InteractionResult.SUCCESS;
        }
        return super.onSneakWrenched(state, context);
    }

    private void toggleHidden(final BlockState state, final Level level, final BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        level.setBlock(pos, state.cycle(HIDDEN), Block.UPDATE_CLIENTS);
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, state.getValue(HIDDEN) ? 0.8F : 1.2F);
    }

    private void toggleSuspension(final Level level, final BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        this.withBlockEntityDo(level, pos, SableTrackBlockEntity::toggleVisualSuspensionHidden);
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, 1.1F);
    }

    @Override
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue(HIDDEN) ? HIDDEN_SELECTION_SHAPE : Shapes.block();
    }

    /**
     * Nobody bumps into a hidden mount, but a lever still finds something to stand on
     */
    @Override
    protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue(HIDDEN) && context != CollisionContext.empty() ? Shapes.empty() : Shapes.block();
    }

    @Override
    public VoxelShape getSubLevelCollisionShape(final BlockGetter level, final BlockState state) {
        return state.getValue(HIDDEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected VoxelShape getOcclusionShape(final BlockState state) {
        return state.getValue(HIDDEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue(HIDDEN) ? Shapes.empty() : super.getVisualShape(state, level, pos, context);
    }

    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return state.getValue(HIDDEN) || super.propagatesSkylightDown(state);
    }

    @Override
    protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.getValue(HIDDEN) ? 1.0F : super.getShadeBrightness(state, level, pos);
    }

    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return state.getValue(HIDDEN) ? RenderShape.INVISIBLE : super.getRenderShape(state);
    }

    @Override
    public Class<SableTrackBlockEntity> getBlockEntityClass() {
        return SableTrackBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SableTrackBlockEntity> getBlockEntityType() {
        return TracksBlockEntityTypes.SABLE_TRACK.get();
    }
}
