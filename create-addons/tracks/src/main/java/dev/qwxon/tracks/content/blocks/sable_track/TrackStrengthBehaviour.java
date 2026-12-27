package dev.qwxon.tracks.content.blocks.sable_track;

import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import dev.qwxon.tracks.content.items.SuspensionKeyItem;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The strength of the suspension, and every other setting while the player holds the suspension key
 */
public class TrackStrengthBehaviour extends ServerScrollValueBehaviour {
    private final SableTrackBlockEntity track;

    public TrackStrengthBehaviour(final SableTrackBlockEntity track) {
        super(track);
        this.track = track;
    }

    /**
     * A mount placed with a part of its data must not lose its strength
     */
    @Override
    public void read(final ValueInput view, final boolean clientPacket) {
        super.read(view, clientPacket);
        if (this.value < SableTrackBlockEntity.MIN_STRENGTH) {
            this.value = SableTrackBlockEntity.DEFAULT_STRENGTH;
        }
    }

    @Override
    public void setValueSettings(final Player player, final ValueSettings settings, final boolean ctrlDown) {
        this.track.applyBoard(SuspensionKeyItem.tuningModeOf(player), settings.value());
        this.playFeedbackSound(this);
    }

    /**
     * The board takes the clicks of the key over: a short one is one step, as on wheel mounts
     */
    @Override
    public void onShortInteract(final Player player, final InteractionHand hand, final Direction side, final BlockHitResult hitResult) {
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof final SuspensionKeyItem key) {
            key.adjust(stack, this.getLevel(), this.getPos(), side, player);
        } else {
            super.onShortInteract(player, hand, side, hitResult);
        }
    }
}
