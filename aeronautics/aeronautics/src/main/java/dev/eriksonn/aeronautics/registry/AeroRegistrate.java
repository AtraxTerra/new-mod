package dev.eriksonn.aeronautics.registry;

import java.util.function.Supplier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.core.RegistryEntry;
import dev.eriksonn.aeronautics.content.blocks.hot_air.lifting_gas.LiftingGasType;
import dev.eriksonn.aeronautics.index.AeroRegistries;
import net.minecraft.resources.Identifier;

public class AeroRegistrate extends SimulatedRegistrate {
    public AeroRegistrate(final Identifier initialSection, final String modId) {
        super(initialSection, modId);
    }

    public <T extends LiftingGasType> RegistryEntry<LiftingGasType, T> liftingGasType(final String name, final Supplier<T> type) {
        return this.simple(name, AeroRegistries.Keys.LIFTING_GAS_TYPE, type);
    }
}
