package dev.qwxon.tracks.mixin;

import com.zurrtum.create.content.kinetics.base.HorizontalKineticBlock;
import dev.qwxon.tracks.mixin_interface.WheelMountOffsetAccess;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlock;
import dev.ryanhcode.sable.api.block.BlockSubLevelCollisionShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The wheel mounts of Offroad can be hidden like track mounts: sneaking, a click on the top hides the block and a click
 * on the front hides the suspension.
 */
@Mixin(WheelMountBlock.class)
public abstract class WheelMountBlockMixin extends HorizontalKineticBlock implements BlockSubLevelCollisionShape {
    @Unique
    private static final BooleanProperty TRACKS_HIDDEN = BooleanProperty.create("tracks_hidden");
    @Unique
    private static final VoxelShape TRACKS_HIDDEN_SELECTION_SHAPE = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);

    protected WheelMountBlockMixin(final Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void tracks$initHiddenProperty(final Properties properties, final CallbackInfo ci) {
        this.registerDefaultState(this.defaultBlockState().setValue(TRACKS_HIDDEN, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void tracks$createHiddenState(final StateDefinition.Builder<Block, BlockState> builder, final CallbackInfo ci) {
        builder.add(TRACKS_HIDDEN);
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void tracks$hide(final ItemStack heldItem, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult, final CallbackInfoReturnable<InteractionResult> cir) {
        final InteractionResult result = player.isShiftKeyDown() ? tracks$toggle(state, level, pos, hitResult.getDirection()) : null;
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Override
    public InteractionResult onSneakWrenched(final BlockState state, final UseOnContext context) {
        final InteractionResult result = tracks$toggle(state, context.getLevel(), context.getClickedPos(), context.getClickedFace());
        return result != null ? result : super.onSneakWrenched(state, context);
    }

    @Unique
    private static @Nullable InteractionResult tracks$toggle(final BlockState state, final Level level, final BlockPos pos, final Direction face) {
        if (face == Direction.UP) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.cycle(TRACKS_HIDDEN), Block.UPDATE_CLIENTS);
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, state.getValue(TRACKS_HIDDEN) ? 0.8F : 1.2F);
            }
            return InteractionResult.SUCCESS;
        }
        if (face == state.getValue(HORIZONTAL_FACING)) {
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final WheelMountOffsetAccess wheelMount) {
                wheelMount.tracks$toggleVisualSuspensionHidden();
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, 1.1F);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void tracks$hiddenShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context, final CallbackInfoReturnable<VoxelShape> cir) {
        if (state.getValue(TRACKS_HIDDEN)) {
            cir.setReturnValue(TRACKS_HIDDEN_SELECTION_SHAPE);
        }
    }

    @Override
    protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue(TRACKS_HIDDEN) && context != CollisionContext.empty() ? Shapes.empty() : Shapes.block();
    }

    @Override
    public VoxelShape getSubLevelCollisionShape(final BlockGetter level, final BlockState state) {
        return state.getValue(TRACKS_HIDDEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected VoxelShape getOcclusionShape(final BlockState state) {
        return state.getValue(TRACKS_HIDDEN) ? Shapes.empty() : super.getOcclusionShape(state);
    }

    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return state.getValue(TRACKS_HIDDEN) ? RenderShape.INVISIBLE : super.getRenderShape(state);
    }
}
