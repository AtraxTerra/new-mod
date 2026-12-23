package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.BrassDiodeScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_inductor.RedstoneInductorBlock;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_inductor.RedstoneInductorBlockEntity;
import dev.simulated_team.simulated.mixin.accessor.ScrollValueBehaviourAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class RedstoneInductorScrollBehaviour extends BrassDiodeScrollValueBehaviour {

    public RedstoneInductorScrollBehaviour(final RedstoneInductorBlockEntity be) {
        super(be);
        ((ScrollValueBehaviourAccessor) this).simulated$setSlotPositioning(new RedstoneInductorValueBox());
        this.withFormatter(this::format);
    }

    private MutableComponent instantName() {
        final boolean inverted = this.blockEntity.getBlockState().getValue(RedstoneInductorBlock.INVERTED);
        return Component.translatable("block.simulated.redstone_inductor." + (inverted ? "invert" : "copy"));
    }

    private String format(final int value) {
        if (value == 0) {
            return this.instantName().getString();
        }
        if (value <= 60) {
            return value + "t";
        }
        if (value < 20 * 60) {
            return (value / 20) + "s";
        }
        return (value / 20 / 60) + "m";
    }

    @Override
    public MutableComponent formatSettings(final ValueSettings settings) {
        final int row = settings.row();
        final int column = settings.value();

        if (row == 0 && column == 0) {
            return this.instantName();
        }

        return Component.literal(switch (row) {
            case 1 -> "0:" + (column < 10 ? "0" : "") + column;
            case 2 -> column + ":00";
            default -> column + "t";
        });
    }
}
