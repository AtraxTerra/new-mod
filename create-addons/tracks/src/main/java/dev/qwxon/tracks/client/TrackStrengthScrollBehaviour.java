package dev.qwxon.tracks.client;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import dev.qwxon.tracks.content.blocks.sable_track.SableTrackBlock;
import dev.qwxon.tracks.content.blocks.sable_track.SableTrackBlockEntity;
import dev.qwxon.tracks.content.blocks.sable_track.TrackStrengthBehaviour;
import dev.qwxon.tracks.content.items.SuspensionKeyItem;
import dev.qwxon.tracks.content.items.SuspensionKeyItem.TuningMode;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The board of a track mount: the strength of the suspension, or the setting picked on the suspension key in hand
 */
public class TrackStrengthScrollBehaviour extends ScrollValueBehaviour<SableTrackBlockEntity, TrackStrengthBehaviour> {
    private static final Component STRENGTH = Component.translatable("tracks.scroll_option.track_suspension_strength");

    public TrackStrengthScrollBehaviour(final SableTrackBlockEntity track) {
        super(STRENGTH, track, new ValueBox());
    }

    private static TuningMode mode() {
        final Player player = Minecraft.getInstance().player;
        return player == null ? TuningMode.STRENGTH : SuspensionKeyItem.tuningModeOf(player);
    }

    /**
     * Asked first by whoever shows the setting, which reads the label next
     */
    @Override
    public boolean isActive() {
        final TuningMode mode = mode();
        this.setLabel(mode == TuningMode.STRENGTH ? STRENGTH : mode.title());
        return true;
    }

    @Override
    public String formatValue() {
        final TuningMode mode = mode();
        return mode.format(this.blockEntity.getTuning(mode.key));
    }

    @Override
    public ValueSettings getValueSettings() {
        final TuningMode mode = mode();
        final double value = this.blockEntity.getTuning(mode.key);
        return new ValueSettings(0, mode == TuningMode.STRENGTH ? (int) value : SuspensionKeyItem.tuningToBoard(value));
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        final TuningMode mode = SuspensionKeyItem.tuningModeOf(player);
        if (mode == TuningMode.STRENGTH) {
            return new ValueSettingsBoard(STRENGTH, SableTrackBlockEntity.MAX_STRENGTH, 20,
                    ImmutableList.of(Component.translatable("tracks.scroll_option.track_suspension_strength_label")), new ValueSettingsFormatter());
        }
        return new ValueSettingsBoard(mode.title(), SuspensionKeyItem.BOARD_STEPS, 10, ImmutableList.of(mode.title()),
                new ValueSettingsFormatter(settings -> Component.literal(mode.format(SuspensionKeyItem.boardToTuning(settings.value())))));
    }

    private static final class ValueBox extends ValueBoxTransform {

        private static float angle(final BlockState state) {
            return AngleHelper.horizontalAngle(state.getValue(SableTrackBlock.HORIZONTAL_FACING)) + 180.0F;
        }

        @Override
        public void rotate(final BlockState state, final PoseStack ms) {
            TransformStack.of(ms).rotateYDegrees(angle(state)).rotateXDegrees(90.0F);
        }

        @Override
        public Vec3 getLocalOffset(final BlockState state) {
            return VecHelper.rotateCentered(VecHelper.voxelSpace(8.0, 15.5, 11.0), angle(state), Direction.Axis.Y);
        }

        /**
         * With the key, the whole mount opens the board
         */
        @Override
        public boolean testHit(final LevelAccessor level, final BlockPos pos, final BlockState state, final Vec3 localHit) {
            final Player player = Minecraft.getInstance().player;
            final ItemStack key = player == null ? ItemStack.EMPTY : SuspensionKeyItem.heldBy(player);
            if (!key.isEmpty()) {
                return SuspensionKeyItem.getMode(key).isTuning();
            }
            return localHit.distanceTo(this.getLocalOffset(state)) < this.scale / 3.0F;
        }
    }
}
