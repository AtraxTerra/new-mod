package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.GeneratingKineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The tooltips that Create gives to every kinetic block
 */
public final class KineticTooltips {

    @Nullable
    private static KineticTooltipBehaviour<?> of(final Object blockEntity) {
        if (blockEntity instanceof final GeneratingKineticBlockEntity generating) {
            return new GeneratingKineticTooltipBehaviour<>(generating);
        }

        return blockEntity instanceof final KineticBlockEntity kinetic ? new KineticTooltipBehaviour<>(kinetic) : null;
    }

    public static boolean goggles(final Object blockEntity, final List<Component> tooltip, final boolean isPlayerSneaking) {
        final KineticTooltipBehaviour<?> behaviour = of(blockEntity);
        return behaviour != null && behaviour.addToGoggleTooltip(tooltip, isPlayerSneaking);
    }

    public static boolean hover(final Object blockEntity, final List<Component> tooltip, final boolean isPlayerSneaking) {
        final KineticTooltipBehaviour<?> behaviour = of(blockEntity);
        return behaviour != null && behaviour.addToTooltip(tooltip, isPlayerSneaking);
    }

    private KineticTooltips() {
    }
}
