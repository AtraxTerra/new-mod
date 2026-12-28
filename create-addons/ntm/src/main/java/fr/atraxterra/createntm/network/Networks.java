package fr.atraxterra.createntm.network;

import net.neoforged.fml.ModList;

/** Applied Energistics 2 is optional: nothing else of this package is touched without it. */
public final class Networks {
    public static final String AE2 = "ae2";
    public static final boolean PRESENT = ModList.get().isLoaded(AE2);

    private Networks() {
    }

    public static void register() {
        if (PRESENT) {
            NetworkTurns.register();
        }
    }
}
