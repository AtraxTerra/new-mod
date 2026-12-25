package fr.atraxterra.ondedechoc.engine;

/** Un tirage leger et reproductible : la meme graine donne la meme explosion. */
public final class Rng {

    private long state;

    public Rng(long seed) {
        this.state = seed * 0x9E3779B97F4A7C15L + 0x2545F4914F6CDD1DL;
    }

    private long bits() {
        long z = state += 0x9E3779B97F4A7C15L;
        z = (z ^ z >>> 30) * 0xBF58476D1CE4E5B9L;
        z = (z ^ z >>> 27) * 0x94D049BB133111EBL;
        return z ^ z >>> 31;
    }

    /** Entre 0 et 1. */
    public float unit() {
        return (bits() >>> 40) * 0x1.0p-24f;
    }

    public float range(float min, float max) {
        return min + (max - min) * unit();
    }

    /** Entre -1 et 1. */
    public float signed() {
        return unit() * 2f - 1f;
    }

    /** Une valeur centree sur 0, le plus souvent entre -1 et 1. */
    public float bell() {
        return (unit() + unit() + unit()) * 2f / 1.5f - 2f;
    }

    public float angle() {
        return unit() * (float) (Math.PI * 2);
    }

    public int below(int bound) {
        return (int) (unit() * bound);
    }
}
