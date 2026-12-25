package fr.atraxterra.ondedechoc.engine;

/** Les courbes communes aux effets : tout y est fonction du temps, rien ne s'accumule d'une image a l'autre. */
public final class Curves {

    private Curves() {
    }

    public static float clamp(float v, float min, float max) {
        return v < min ? min : Math.min(v, max);
    }

    public static float unit(float v) {
        return v < 0f ? 0f : Math.min(v, 1f);
    }

    public static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** Passage doux de 0 a 1 entre {@code a} et {@code b}. */
    public static float smooth(float a, float b, float v) {
        float t = unit((v - a) / (b - a));
        return t * t * (3f - 2f * t);
    }

    /** Un elan que l'air freine : 0 au depart, 1 a la fin ; {@code rate} par seconde. */
    public static float drag(float t, float rate) {
        return t <= 0f ? 0f : 1f - (float) Math.exp(-rate * t);
    }

    /** Monte en {@code in} secondes, puis retombe d'un facteur e toutes les {@code out} secondes. */
    public static float pulse(float t, float in, float out) {
        if (t <= 0f) {
            return 0f;
        }
        return t < in ? t / in : (float) Math.exp((in - t) / out);
    }

    public static float sin(float v) {
        return (float) Math.sin(v);
    }

    public static float cos(float v) {
        return (float) Math.cos(v);
    }
}
