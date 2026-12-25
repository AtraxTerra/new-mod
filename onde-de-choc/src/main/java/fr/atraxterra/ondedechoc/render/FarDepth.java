package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.textures.GpuTextureView;
import org.jspecify.annotations.Nullable;

/** La profondeur d'un relief lointain dessine hors du jeu, s'il y en a un. */
public final class FarDepth {

    private static @Nullable Source source;

    private FarDepth() {
    }

    public static void use(Source other) {
        source = other;
    }

    static @Nullable Source source() {
        return source;
    }

    /** Ce qui dessine ce relief ; distance = b / (a + profondeur). */
    public interface Source {
        /** Null tant que rien n'est dessine. */
        @Nullable GpuTextureView depth();

        /** Son image, dont l'opacite dit ou il a peint ; null si elle n'est pas connue. */
        @Nullable GpuTextureView color();

        float a();

        float b();

        /** La profondeur la ou rien n'est dessine : 0 ou 1. */
        float empty();

        /** De la premiere a la seconde de ces distances, le relief du jeu laisse la place au lointain. */
        float fadeStart();

        float fadeEnd();

        /** L'image va etre remplacee, ou ne sert plus. */
        void forget();
    }
}
