package dev.simulated_team.simulated.api.tooltip;

import com.zurrtum.create.content.contraptions.AssemblyException;
import org.jetbrains.annotations.Nullable;

/**
 * A block entity that shows why its last assembly failed
 */
public interface AssemblyExceptionHolder {
    @Nullable
    AssemblyException getLastAssemblyException();
}
