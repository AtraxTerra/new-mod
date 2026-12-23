package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.BrassDiodeScrollValueBehaviour;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator.RedstoneAccumulatorBlockEntity;
import dev.simulated_team.simulated.mixin.accessor.ScrollValueBehaviourAccessor;
import net.minecraft.network.chat.Component;

public class RedstoneAccumulatorScrollBehaviour extends BrassDiodeScrollValueBehaviour {

    public RedstoneAccumulatorScrollBehaviour(final RedstoneAccumulatorBlockEntity be) {
        super(be);
        ((ScrollValueBehaviourAccessor) this).simulated$setSlotPositioning(new RedstoneAccumulatorValueBox());
        this.setLabel(Component.translatable("block.simulated.redstone_accumulator.input_delay"));
        this.withFormatter(RedstoneAccumulatorScrollBehaviour::format);
    }

    private static String format(final int value) {
        if (value < 20)
            return value + "t";
        if (value < 20 * 60)
            return (value / 20) + "s";
        return (value / 20 / 60) + "m";
    }
}
