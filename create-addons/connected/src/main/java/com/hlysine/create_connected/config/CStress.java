package com.hlysine.create_connected.config;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.registrate.BlockBuilder;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.function.UnaryOperator;

public class CStress extends ConfigBase {
    // bump this version to reset configured values.
    private static final int VERSION = 1;

    private static final Object2DoubleMap<Identifier> DEFAULT_IMPACTS = new Object2DoubleOpenHashMap<>();
    private static final Object2DoubleMap<Identifier> DEFAULT_CAPACITIES = new Object2DoubleOpenHashMap<>();

    protected final Map<Identifier, ConfigValue<Double>> capacities = new HashMap<>();
    protected final Map<Identifier, ConfigValue<Double>> impacts = new HashMap<>();

    @Override
    public void registerAll(ModConfigSpec.Builder builder) {
        builder.comment(".", Comments.su, Comments.impact)
                .push("impact");
        DEFAULT_IMPACTS.forEach((id, value) -> this.impacts.put(id, builder.define(id.getPath(), value)));
        builder.pop();

        builder.comment(".", Comments.su, Comments.capacity)
                .push("capacity");
        DEFAULT_CAPACITIES.forEach((id, value) -> this.capacities.put(id, builder.define(id.getPath(), value)));
        builder.pop();
    }

    @Override
    public @NotNull String getName() {
        return "stressValues.v" + VERSION;
    }

    @Nullable
    public DoubleSupplier getImpact(Block block) {
        ConfigValue<Double> value = this.impacts.get(BuiltInRegistries.BLOCK.getKey(block));
        return value == null ? null : value::get;
    }

    @Nullable
    public DoubleSupplier getCapacity(Block block) {
        ConfigValue<Double> value = this.capacities.get(BuiltInRegistries.BLOCK.getKey(block));
        return value == null ? null : value::get;
    }

    public static <B extends Block, P> UnaryOperator<BlockBuilder<B, P>> setNoImpact() {
        return setImpact(0);
    }

    public static <B extends Block, P> UnaryOperator<BlockBuilder<B, P>> setImpact(double value) {
        return builder -> {
            DEFAULT_IMPACTS.put(CreateConnected.asResource(builder.getName()), value);
            return builder;
        };
    }

    public static <B extends Block, P> UnaryOperator<BlockBuilder<B, P>> setCapacity(double value) {
        return builder -> {
            DEFAULT_CAPACITIES.put(CreateConnected.asResource(builder.getName()), value);
            return builder;
        };
    }

    private static class Comments {
        static String su = "[in Stress Units]";
        static String impact =
                "Configure the individual stress impact of mechanical blocks. Note that this cost is doubled for every speed increase it receives.";
        static String capacity = "Configure how much stress a source can accommodate for.";
    }
}
