package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.render.Fire;

/** La couleur de la lumiere que chaque feu jette autour de lui. */
final class Tones {

    private static final float[][] LIGHT = {
            {1f, 0.62f, 0.26f}, {0.45f, 1f, 0.35f}, {0.72f, 0.40f, 1f}, {0.40f, 0.72f, 1f},
            {1f, 0.16f, 0.16f}, {0.35f, 1f, 0.92f}, {0.60f, 0.76f, 1f}
    };

    /** L'eau soulevee : des embruns, jamais tout a fait blancs. */
    static final float[] SPRAY = {0.70f, 0.76f, 0.80f};

    private Tones() {
    }

    /** Le meme ton, tire vers le blanc. */
    static float[] pale(float[] tone, float white) {
        return new float[]{Curves.mix(tone[0], 1f, white), Curves.mix(tone[1], 1f, white), Curves.mix(tone[2], 1f, white)};
    }

    /** La couleur de ce qui s'eleve du sol : sa poussiere, ou de l'eau. */
    static float[] soil(Ground ground) {
        return ground.water ? SPRAY : new float[]{ground.r, ground.g, ground.b};
    }

    static float[] of(Fire fire) {
        return LIGHT[fire.ordinal()];
    }
}
