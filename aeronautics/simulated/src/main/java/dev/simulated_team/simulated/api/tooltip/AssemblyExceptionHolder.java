package dev.simulated_team.simulated.api.tooltip;

import java.util.List;
import net.minecraft.network.chat.Component;
import com.zurrtum.create.content.contraptions.AssemblyException;
import org.jetbrains.annotations.Nullable;

/**
 * A block entity that shows why its last assembly failed
 */
public interface AssemblyExceptionHolder {
    @Nullable
    AssemblyException getLastAssemblyException();

    /**
     * Shows another problem, if the last assembly worked
     *
     * @return if there is a problem
     */
    default boolean addProblemToTooltip(final List<Component> tooltip) {
        return false;
    }
}
