package dev.eriksonn.aeronautics.index;

import dev.eriksonn.aeronautics.Aeronautics;
import dev.simulated_team.simulated.data.advancements.SimulatedAdvancement;

public class AeroAdvancements {
    public static final SimulatedAdvancement ROOT = SimulatedAdvancement.external(Aeronautics.MOD_ID, "root");
    public static final SimulatedAdvancement HIGH_FASHION = SimulatedAdvancement.external(Aeronautics.MOD_ID, "high_fashion");
    public static final SimulatedAdvancement HEAD_IN_THE_CLOUDS = SimulatedAdvancement.create(Aeronautics.MOD_ID, "head_in_the_clouds");
    public static final SimulatedAdvancement SONG_OF_THE_SKY = SimulatedAdvancement.external(Aeronautics.MOD_ID, "song_of_the_sky");
    public static final SimulatedAdvancement FOR_EVERY_ACTION = SimulatedAdvancement.create(Aeronautics.MOD_ID, "for_every_action");
    public static final SimulatedAdvancement IN_THRUST_WE_TRUST = SimulatedAdvancement.create(Aeronautics.MOD_ID, "in_thrust_we_trust");
    public static final SimulatedAdvancement HEAVIER_ARTILLERY = SimulatedAdvancement.create(Aeronautics.MOD_ID, "heavier_artillery");
    public static final SimulatedAdvancement GHOSTBUSTER = SimulatedAdvancement.create(Aeronautics.MOD_ID, "ghostbuster");
    public static final SimulatedAdvancement UNIDENTIFIED_FLOATING_OBJECT = SimulatedAdvancement.create(Aeronautics.MOD_ID, "unidentified_floating_object");
    public static final SimulatedAdvancement NOW_AVAILABLE_IN_PINK = SimulatedAdvancement.create(Aeronautics.MOD_ID, "now_available_in_pink");

    public static void init() {
    }
}
