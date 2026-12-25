package fr.atraxterra.ondedechoc.compat;

import net.minecraft.world.entity.Entity;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

/** Ce qu'il faut savoir d'un champignon de Leafia, sans dependre de ses classes. */
final class LeafiaTorex {

    private static MethodHandle sound;

    private LeafiaTorex() {
    }

    /** Leafia peut demander un champignon muet. */
    static boolean loud(Entity torex) {
        try {
            if (sound == null) {
                sound = MethodHandles.publicLookup().unreflect(torex.getClass().getMethod("soundEnabled"));
            }
            return (boolean) sound.invoke(torex);
        } catch (Throwable absent) {
            return true;
        }
    }
}
