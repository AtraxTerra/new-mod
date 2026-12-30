package fr.atraxterra.createntm;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The rates between the two mods, in {@code config/create_ntm-server.toml}.
 *
 * <p>One level of a boiler of Create is 16 384 SU, and what a coal burning in a Blaze Burner gives. In NTM the same coal burns a little
 * longer in a firebox and gives 200 TU a tick, and the best turbines make 200 HE of them. The three are taken as the same power, so that a coal is worth
 * the same in both mods. A motor and an alternator each lose a fifth of it: no loop feeds itself.
 */
public final class NtmConfig {
    public static final ModConfigSpec SPEC;
    /** The stress a motor bears and an alternator takes, for one RPM: 16 384 SU at 256 RPM. */
    public static final ModConfigSpec.DoubleValue STRESS_PER_RPM;
    public static final ModConfigSpec.IntValue MOTOR_HE;
    public static final ModConfigSpec.IntValue ALTERNATOR_HE;
    public static final ModConfigSpec.IntValue HEAT_PER_LEVEL;
    public static final ModConfigSpec.IntValue BURNER_HEAT;
    /** The hardness of a vein of NTM in the bedrock for a drill of Create: 512 is 100 seconds at 256 RPM. */
    public static final ModConfigSpec.DoubleValue VEIN_HARDNESS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("energy");
        STRESS_PER_RPM = builder.comment("Stress units for one RPM: what an electric motor bears, and what an alternator takes")
            .defineInRange("stress_per_rpm", 64.0, 1.0, 65536.0);
        MOTOR_HE = builder.comment("HE a tick for an electric motor at 256 RPM with a full load. Keep it above alternator_he, or energy comes from nothing")
            .defineInRange("motor_he", 250, 1, 1_000_000);
        ALTERNATOR_HE = builder.comment("HE a tick from an alternator at 256 RPM")
            .defineInRange("alternator_he", 160, 1, 1_000_000);
        builder.pop().push("heat");
        HEAT_PER_LEVEL = builder.comment("TU a tick for one heat level of a boiler of Create, or for a heated basin at work")
            .defineInRange("heat_per_level", 200, 1, 1_000_000);
        BURNER_HEAT = builder.comment("TU a tick from a burning Blaze Burner to the machine of NTM above it, twice as much when it is seething")
            .defineInRange("blaze_burner_heat", 200, 0, 1_000_000);
        builder.pop().push("mining");
        VEIN_HARDNESS = builder.comment("Hardness of a bedrock vein of the first tier for the drills of Create: 512 is one extraction in 100 seconds at 256 RPM.",
                "Half as much again for each tier, and three times as much where NTM asks for a drilling fluid")
            .defineInRange("bedrock_vein_hardness", 512.0, 1.0, 1_000_000.0);
        builder.pop();
        SPEC = builder.build();
    }

    private NtmConfig() {
    }

    /** The value, or its default while no world is there to have a config. */
    public static int get(ModConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static double get(ModConfigSpec.DoubleValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
