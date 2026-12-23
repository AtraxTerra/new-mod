package dev.simulated_team.simulated.api.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;

/**
 * The stress impacts and capacities of the blocks of a mod
 */
public abstract class StressConfig extends ConfigBase {
    // bump this version to reset configured values.
    private static final int VERSION = 2;

    protected final Map<Identifier, ModConfigSpec.ConfigValue<Double>> capacities = new HashMap<>();
    protected final Map<Identifier, ModConfigSpec.ConfigValue<Double>> impacts = new HashMap<>();

    @Override
    public String getName() {
        return "stressValues.v" + VERSION;
    }

    @Nullable
    public DoubleSupplier getImpact(final Block block) {
        return get(this.impacts, block);
    }

    @Nullable
    public DoubleSupplier getCapacity(final Block block) {
        return get(this.capacities, block);
    }

    @Nullable
    private static DoubleSupplier get(final Map<Identifier, ModConfigSpec.ConfigValue<Double>> values, final Block block) {
        final ModConfigSpec.ConfigValue<Double> value = values.get(BuiltInRegistries.BLOCK.getKey(block));
        return value == null ? null : value::get;
    }
}
