package dev.qwxon.tracks.content.items;

import com.zurrtum.create.AllSoundEvents;
import dev.qwxon.tracks.content.blocks.sable_track.SableTrackBlockEntity;
import dev.qwxon.tracks.mixin_interface.WheelMountOffsetAccess;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/**
 * Tunes the tracks and the wheel mounts of Offroad: a click in the air changes the setting, a click on a mount changes
 * its value by one step, down when sneaking.
 */
public class SuspensionKeyItem extends Item {
    private static final String MODE_TAG = "TracksSuspensionKeyMode";

    public static final double MIN_TUNING = 0.1;
    public static final double MAX_TUNING = 4.0;
    private static final double BOARD_STEP = 0.05;
    public static final int BOARD_STEPS = (int) Math.round((MAX_TUNING - MIN_TUNING) / BOARD_STEP);

    public SuspensionKeyItem(final Properties properties) {
        super(properties);
    }

    public static int tuningToBoard(final double value) {
        return Mth.clamp((int) Math.round((value - MIN_TUNING) / BOARD_STEP), 0, BOARD_STEPS);
    }

    public static double boardToTuning(final int value) {
        return MIN_TUNING + Mth.clamp(value, 0, BOARD_STEPS) * BOARD_STEP;
    }

    public static TuningMode getMode(final ItemStack stack) {
        final TuningMode[] modes = TuningMode.values();
        final int index = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(MODE_TAG, 0);
        return modes[Math.floorMod(index, modes.length)];
    }

    /**
     * @return the key a player holds, or an empty stack
     */
    public static ItemStack heldBy(final Player player) {
        for (final InteractionHand hand : InteractionHand.values()) {
            final ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof SuspensionKeyItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * @return the setting that the board of a track shows this player
     */
    public static TuningMode tuningModeOf(final Player player) {
        final ItemStack key = heldBy(player);
        final TuningMode mode = key.isEmpty() ? TuningMode.STRENGTH : getMode(key);
        return mode.isTuning() ? mode : TuningMode.STRENGTH;
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        final TuningMode[] modes = TuningMode.values();
        final TuningMode mode = modes[Math.floorMod(getMode(stack).ordinal() + (player.isShiftKeyDown() ? -1 : 1), modes.length)];
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(MODE_TAG, mode.ordinal()));

        if (!level.isClientSide()) {
            AllSoundEvents.CRAFTER_CLICK.playOnServer(level, player.blockPosition(), 0.45F, 1.0F);
            player.sendOverlayMessage(Component.translatable("item.tracks.suspension_key.mode", mode.title()).withStyle(ChatFormatting.GOLD));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(final UseOnContext context) {
        return this.adjust(context.getItemInHand(), context.getLevel(), context.getClickedPos(), context.getClickedFace(), context.getPlayer());
    }

    public InteractionResult adjust(final ItemStack stack, final Level level, final BlockPos pos, final Direction face, @Nullable final Player player) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SableTrackBlockEntity) && !(blockEntity instanceof WheelMountOffsetAccess)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            final int direction = player != null && player.isShiftKeyDown() ? -1 : 1;
            final TuningMode mode = getMode(stack);
            final MutableComponent message = switch (mode) {
                case RESET -> reset(blockEntity);
                case POSITION -> move(blockEntity, face, direction);
                default -> tune(blockEntity, mode, direction);
            };
            AllSoundEvents.CRAFTER_CLICK.playOnServer(level, pos, 0.45F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            if (player != null) {
                player.sendOverlayMessage(message.withStyle(ChatFormatting.GRAY));
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static MutableComponent reset(final BlockEntity blockEntity) {
        if (blockEntity instanceof final SableTrackBlockEntity track) {
            track.resetConnectedTrack();
        } else if (blockEntity instanceof final WheelMountOffsetAccess wheel) {
            wheel.tracks$resetTuning();
        }
        return Component.translatable("item.tracks.suspension_key.tuned", TuningMode.RESET.title(), "-");
    }

    private static MutableComponent tune(final BlockEntity blockEntity, final TuningMode mode, final int direction) {
        if (blockEntity instanceof final SableTrackBlockEntity track) {
            return Component.translatable("item.tracks.suspension_key.tuned", mode.title(), mode.format(track.adjustTuning(mode.key, direction)));
        } else if (blockEntity instanceof final WheelMountOffsetAccess wheel && mode.supportsWheel()) {
            return Component.translatable("item.tracks.suspension_key.tuned", mode.title(), mode.format(wheel.tracks$adjustTuning(mode.key, direction)));
        }
        return Component.translatable("item.tracks.suspension_key.unsupported", mode.title());
    }

    /**
     * The clicked face tells which way the wheel goes
     */
    private static MutableComponent move(final BlockEntity blockEntity, final Direction face, final int direction) {
        final Direction facing = blockEntity.getBlockState().getValue(WheelMountBlock.HORIZONTAL_FACING);
        final String way = face.getAxis() == Direction.Axis.Y ? "depth" : face.getAxis() == facing.getAxis() ? "height" : "side";
        final double value;
        if (blockEntity instanceof final SableTrackBlockEntity track) {
            value = switch (way) {
                case "depth" -> track.adjustLongitudinalOffset(direction);
                case "side" -> track.adjustLateralOffset(direction);
                default -> track.adjustHeightOffset(direction);
            };
        } else {
            final WheelMountOffsetAccess wheel = (WheelMountOffsetAccess) blockEntity;
            value = switch (way) {
                case "depth" -> wheel.tracks$adjustLongitudinalOffset(direction);
                case "side" -> wheel.tracks$adjustLateralOffset(direction);
                default -> wheel.tracks$adjustHeightOffset(direction);
            };
        }
        return Component.translatable("item.tracks.suspension_key.position." + way, String.format(Locale.ROOT, "%.3f", value));
    }

    public enum TuningMode {
        STRENGTH("strength", false),
        SPRING("spring", true),
        DAMPING("damping", true),
        BUMP_CLEARANCE("bump_clearance", false),
        BUMP_FORCE("bump_force", false),
        MAX_IMPULSE("max_impulse", false),
        DRIVE("drive", true),
        GRIP("grip", true),
        RESET("reset", true),
        POSITION("position", true);

        public final String key;
        private final boolean supportsWheel;

        TuningMode(final String key, final boolean supportsWheel) {
            this.key = key;
            this.supportsWheel = supportsWheel;
        }

        public MutableComponent title() {
            return Component.translatable("item.tracks.suspension_key.mode." + this.key);
        }

        public boolean supportsWheel() {
            return this.supportsWheel;
        }

        public boolean isTuning() {
            return this != RESET && this != POSITION;
        }

        public String format(final double value) {
            return String.format(Locale.ROOT, this == STRENGTH ? "%.0f" : "%.2fx", value);
        }
    }
}
