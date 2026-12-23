package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.client.api.goggles.IHaveHoveringInformation;
import com.zurrtum.create.client.content.contraptions.IDisplayAssemblyExceptions;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.TooltipBehaviour;
import com.zurrtum.create.content.contraptions.AssemblyException;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import dev.simulated_team.simulated.api.tooltip.AssemblyExceptionHolder;
import dev.simulated_team.simulated.api.tooltip.GoggleInformation;
import dev.simulated_team.simulated.api.tooltip.HoverInformation;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Lets block entities describe themselves, and falls back to the tooltips of kinetic blocks
 */
public class BlockEntityTooltipBehaviour<T extends SmartBlockEntity> extends TooltipBehaviour<T> implements IHaveGoggleInformation, IHaveHoveringInformation, IDisplayAssemblyExceptions {

    public BlockEntityTooltipBehaviour(final T blockEntity) {
        super(blockEntity);
    }

    @Override
    public boolean addToGoggleTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
        return this.blockEntity instanceof final GoggleInformation information
                ? information.addToGoggleTooltip(tooltip, isPlayerSneaking)
                : KineticTooltips.goggles(this.blockEntity, tooltip, isPlayerSneaking);
    }

    @Override
    public boolean addToTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
        return this.blockEntity instanceof final HoverInformation information
                ? information.addToTooltip(tooltip, isPlayerSneaking)
                : KineticTooltips.hover(this.blockEntity, tooltip, isPlayerSneaking);
    }

    @Override
    public boolean addExceptionToTooltip(final List<Component> tooltip) {
        return IDisplayAssemblyExceptions.super.addExceptionToTooltip(tooltip)
                || this.blockEntity instanceof final AssemblyExceptionHolder holder && holder.addProblemToTooltip(tooltip);
    }

    @Override
    @Nullable
    public AssemblyException getLastAssemblyException() {
        return this.blockEntity instanceof final AssemblyExceptionHolder holder ? holder.getLastAssemblyException() : null;
    }
}
