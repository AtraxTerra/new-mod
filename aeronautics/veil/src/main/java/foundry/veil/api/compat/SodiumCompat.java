package foundry.veil.api.compat;

import foundry.veil.Veil;

/**
 * Reduced to the detection of Sodium: the rendering hooks of the original are not part of this 26.2 subset.
 */
public interface SodiumCompat {

    static boolean isLoaded() {
        return Veil.SODIUM;
    }
}
