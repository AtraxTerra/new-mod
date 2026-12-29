// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.function.Supplier;

/**
 * The settings, in the files and under the names of the official mod: a config folder of it is read as it is.
 * NeoForge sends the server's file to the players who join.
 */
public class CDGConfig {
    /**
     * A value of one of the files. Its default stands in while the file is not read: the scenes of the title screen run engines without a world,
     * hence without a server file.
     */
    public static final class Setting<T> implements Supplier<T> {
        private final Supplier<ModConfigSpec> file;
        private final ModConfigSpec.ConfigValue<T> value;

        private Setting(Supplier<ModConfigSpec> file, ModConfigSpec.ConfigValue<T> value) {
            this.file = file;
            this.value = value;
        }

        @Override
        public T get() {
            return file.get().isLoaded() ? value.get() : value.getDefault();
        }
    }

    private static final ModConfigSpec.Builder SERVER_BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec COMMON_SPEC;

    private static ModConfigSpec.Builder named(ModConfigSpec.Builder builder, String name) {
        return builder.translation(CreateDieselGenerators.ID + ".configuration." + name);
    }

    private static <T> Setting<T> client(ModConfigSpec.ConfigValue<T> value) {
        return new Setting<>(() -> CDGConfig.CLIENT_SPEC, value);
    }

    private static <T> Setting<T> server(ModConfigSpec.ConfigValue<T> value) {
        return new Setting<>(() -> CDGConfig.SERVER_SPEC, value);
    }

    private static <T> Setting<T> common(ModConfigSpec.ConfigValue<T> value) {
        return new Setting<>(() -> CDGConfig.COMMON_SPEC, value);
    }

    // Client configs:
    static {
        named(CLIENT_BUILDER, "client").push("Client Configs");
    }

    public static final Setting<Boolean> FUEL_TOOLTIPS = client(named(CLIENT_BUILDER, "fuel_tooltips")
            .comment("Fuel type tooltip on Buckets")
            .define("Fuel tooltips", true));

    public static final Setting<Boolean> ENGINES_EMIT_SOUND_ON_TRAINS = client(named(CLIENT_BUILDER, "engine_sound_on_trains")
            .comment("Diesel Engines emit sounds on trains")
            .define("Diesel Engines emit sounds on trains", true));

    static {
        CLIENT_BUILDER.pop();
        CLIENT_SPEC = CLIENT_BUILDER.build();
    }

    // Server configs:
    static {
        named(SERVER_BUILDER, "server").push("Server Configs");
        named(SERVER_BUILDER, "engines").push("Diesel Engines");
    }

    public static final Setting<Double> TURBOCHARGED_ENGINE_MULTIPLIER = server(named(SERVER_BUILDER, "turbocharger_speed")
            .comment("Turbocharged Diesel Engine Speed Multiplier")
            .defineInRange("Turbocharged Diesel Engine Speed Multiplier", 2d, 0d, 64d));

    public static final Setting<Double> TURBOCHARGED_ENGINE_BURN_RATE_MULTIPLIER = server(named(SERVER_BUILDER, "turbocharger_burn_rate")
            .comment("Turbocharged Diesel Engine Burn Rate Multiplier")
            .defineInRange("Turbocharged Diesel Engine Burn Rate Multiplier", 1d, 0d, 64d));

    public static final Setting<Boolean> NORMAL_ENGINES = server(named(SERVER_BUILDER, "normal_engines")
            .comment("Whether Normal Diesel Engines are enabled")
            .define("Normal Diesel Engines", true));

    public static final Setting<Boolean> MODULAR_ENGINES = server(named(SERVER_BUILDER, "modular_engines")
            .comment("Whether Modular Diesel Engines are enabled")
            .define("Modular Diesel Engines", true));

    public static final Setting<Boolean> HUGE_ENGINES = server(named(SERVER_BUILDER, "huge_engines")
            .comment("Whether Huge Diesel Engines are enabled")
            .define("Huge Diesel Engines", true));

    public static final Setting<Boolean> ENGINES_FILLED_WITH_ITEMS = server(named(SERVER_BUILDER, "engines_filled_by_hand")
            .comment("Whether Diesel Engines can be filled with an Item")
            .define("Engines filled with a bucket", false));

    public static final Setting<Boolean> ENGINES_DISABLED_WITH_REDSTONE = server(named(SERVER_BUILDER, "engines_redstone")
            .comment("Whether Diesel Engines can be disabled with redstone")
            .define("Engines disabled with redstone", true));

    public static final Setting<Boolean> ANALOG_SPEED_CONTROL = server(named(SERVER_BUILDER, "engines_analog")
            .comment("Whether Diesel Engines can be controlled with a analog lever.")
            .define("Engines controlled by analog lever", true));

    static {
        SERVER_BUILDER.pop();
        named(SERVER_BUILDER, "oil").push("Oil Config");
    }

    public static final Setting<Integer> OIL_CHUNK_INFINITE_THRESHOLD = server(named(SERVER_BUILDER, "oil_infinite_threshold")
            .comment("Oil of a chunk from which it never runs out, in mB")
            .defineInRange("Infinite oil chunk threshold", 10_000_000, 0, Integer.MAX_VALUE));

    public static final Setting<Integer> OIL_CHUNK_THRESHOLD = server(named(SERVER_BUILDER, "oil_threshold")
            .comment("Oil under which a chunk has none, in mB")
            .defineInRange("Oil chunk threshold", 4_000_000, 0, Integer.MAX_VALUE));

    public static final Setting<Boolean> DISABLE_NORMAL_OIL_CHUNKS = server(named(SERVER_BUILDER, "no_normal_oil")
            .comment("No oil outside of the oil-rich biomes")
            .define("Disable normal oil chunks", false));

    public static final Setting<Boolean> DISABLE_HIGH_OIL_CHUNKS = server(named(SERVER_BUILDER, "no_high_oil")
            .comment("No oil in the oil-rich biomes")
            .define("Disable high oil chunks", false));

    public static final Setting<Double> OIL_MULTIPLIER = server(named(SERVER_BUILDER, "oil_multiplier")
            .comment("Oil amount outside of the oil-rich biomes")
            .defineInRange("Normal oil chunks oil amount multiplier", 1.3d, 0d, 1000d));

    public static final Setting<Double> HIGH_OIL_MULTIPLIER = server(named(SERVER_BUILDER, "high_oil_multiplier")
            .comment("Oil amount in the oil-rich biomes")
            .defineInRange("High oil chunks oil amount multiplier", 2d, 0d, 1000d));

    public static final Setting<Double> OIL_CHUNK_SCALE = server(named(SERVER_BUILDER, "oil_map_scale")
            .comment("Scale of the oil map: a higher value makes smaller fields, closer to each other")
            .defineInRange("Oil chunk map scale", 1.0d, 0d, 1000d));

    public static final Setting<Integer> MAX_OIL_SCANNER_LEVEL = server(named(SERVER_BUILDER, "oil_scanner_level")
            .comment("The maximum Y level at which oil scanners can be used")
            .defineInRange("Max Oil Scanner Level", 10000, Integer.MIN_VALUE, Integer.MAX_VALUE));

    static {
        SERVER_BUILDER.pop();
    }

    public static final Setting<Integer> MAX_OIL_BARREL_WIDTH = server(named(SERVER_BUILDER, "oil_barrel_width")
            .comment("Maximum width of oil barrels")
            .defineInRange("Max Oil Barrel Width", 3, 1, 16));

    public static final Setting<Integer> MAX_OIL_BARREL_LENGTH_PER_WIDTH = server(named(SERVER_BUILDER, "oil_barrel_length")
            .comment("Maximum oil barrel length for each unit of width")
            .defineInRange("Max Oil Barrel Length (per width)", 4, 1, 16));

    public static final Setting<Boolean> CANISTER_SPOUT_FILLING = server(named(SERVER_BUILDER, "canister_spout")
            .comment("Whether canisters can be filled by spouts")
            .define("Canister can be filled by spouts", true));

    public static final Setting<Boolean> COMBUSTIBLES_BLOW_UP = server(named(SERVER_BUILDER, "combustibles_blow_up")
            .comment("Whether fuels blow up when ignited")
            .define("Combustibles blow up", true));

    public static final Setting<Integer> DISTILLATION_MIN_HEIGHT = server(named(SERVER_BUILDER, "distillation_height")
            .comment("Minimum height of distillation tower to process recipes")
            .defineInRange("Distillation Tower Minimum Height", 3, 2, 7));

    static {
        SERVER_BUILDER.pop();
        SERVER_SPEC = SERVER_BUILDER.build();
    }

    // Common configs:
    static {
        named(COMMON_BUILDER, "common").push("Common Config");
    }

    public static final Setting<Integer> TOOL_CAPACITY = common(named(COMMON_BUILDER, "tool_capacity")
            .comment("Capacity of Tools requiring Fluids in mB")
            .defineInRange("Capacity of Tools requiring Fluids", 200, 0, 1_000_000));

    public static final Setting<Integer> TOOL_CAPACITY_ENCHANTMENT = common(named(COMMON_BUILDER, "tool_capacity_enchantment")
            .comment("Tool Capacity Enchantment Capacity Addition in mB")
            .defineInRange("Capacity Addition of Tools with Capacity Enchantment", 100, 0, 1_000_000));

    public static final Setting<Integer> CANISTER_CAPACITY = common(named(COMMON_BUILDER, "canister_capacity")
            .comment("Canister Capacity in mB")
            .defineInRange("Capacity of Canisters", 4000, 0, 1_000_000));

    public static final Setting<Integer> CANISTER_CAPACITY_ENCHANTMENT = common(named(COMMON_BUILDER, "canister_capacity_enchantment")
            .comment("Canister Capacity Enchantment Capacity Addition in mB")
            .defineInRange("Capacity Addition of Capacity Enchantment in Canisters", 1000, 0, 1_000_000));

    static {
        COMMON_BUILDER.pop();
        COMMON_SPEC = COMMON_BUILDER.build();
    }

    static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SERVER_SPEC, CreateDieselGenerators.ID + "-server.toml");
        container.registerConfig(ModConfig.Type.COMMON, COMMON_SPEC, CreateDieselGenerators.ID + "-common.toml");
        container.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC, CreateDieselGenerators.ID + "-client.toml");
    }
}
