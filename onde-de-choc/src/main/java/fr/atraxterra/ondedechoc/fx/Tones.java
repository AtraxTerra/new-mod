package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.render.Fire;

/** La couleur de la lumiere que chaque feu jette autour de lui. */
final class Tones {

    private static final float[][] LIGHT = {
            {1f, 0.62f, 0.26f}, {0.45f, 1f, 0.35f}, {0.72f, 0.40f, 1f}, {0.40f, 0.72f, 1f},
            {1f, 0.16f, 0.16f}, {0.35f, 1f, 0.92f}, {0.60f, 0.76f, 1f}
    };

    private Tones() {
    }

    /** Le meme ton, tire vers le blanc. */
    static float[] pale(float[] tone, float white) {
        return new float[]{Curves.mix(tone[0], 1f, white), Curves.mix(tone[1], 1f, white), Curves.mix(tone[2], 1f, white)};
    }

    static float[] of(Fire fire) {
        return LIGHT[fire.ordinal()];
    }
}
