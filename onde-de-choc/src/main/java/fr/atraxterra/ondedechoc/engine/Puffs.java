package fr.atraxterra.ondedechoc.engine;

import java.util.Arrays;

/**
 * Les bouffees a dessiner pour l'image en cours, rangees en tableaux : un effet en pose
 * plusieurs milliers a chaque image, sans creer d'objet.
 */
public final class Puffs {

    /** Bouffee de fumee ou de feu, eclairee. */
    public static final int SMOKE = 0;
    /** Halo additif. */
    public static final int GLOW = 1;
    /** Trait de feu, etire le long de sa vitesse. */
    public static final int STREAK = 2;
    /** Braise ou flocon de cendre. */
    public static final int FLAKE = 3;
    /** Sphere de plasma. */
    public static final int ORB = 4;

    public static final int FLOATS = 8;
    public static final int INTS = 4;

    public float[] floats = new float[1024 * FLOATS];
    public int[] ints = new int[1024 * INTS];
    private int count;
    private float daylight = 1f;
    private float soak;
    private float soakR;
    private float soakG;
    private float soakB;

    public int count() {
        return count;
    }

    /** @param daylight la lumiere du jour, de 0 a 1, qui eclaire la fumee autour de la camera */
    public void clear(float daylight) {
        this.daylight = daylight;
        count = 0;
        soak = 0f;
        soakR = 0f;
        soakG = 0f;
        soakB = 0f;
    }

    /** A quel point la camera est prise dans la fumee : 0 dehors, 1 on n'y voit plus rien. */
    public float soak() {
        return 1f - (float) Math.exp(-1.5f * soak);
    }

    /** La couleur de cette fumee, composante par composante. */
    public float soakRed() {
        return soak == 0f ? 0f : soakR / soak;
    }

    public float soakGreen() {
        return soak == 0f ? 0f : soakG / soak;
    }

    public float soakBlue() {
        return soak == 0f ? 0f : soakB / soak;
    }

    /**
     * @param x      place par rapport a la camera, en blocs
     * @param size   rayon, en blocs
     * @param turn   rotation du motif, en radians (longueur relative pour un trait)
     * @param seed   graine du motif, entre 0 et 1
     * @param wear   usure : 0 pleine, 1 entierement dissipee
     * @param heat   chaleur : 0 froide, 1 a blanc
     * @param tint   couleur et opacite, ABGR
     * @param macro  normale d'ensemble et son poids (direction pour un trait), 4 octets signes
     * @param glow   lumiere recue du foyer et numero de palette
     * @param misc   lumiere du ciel, des blocs, relief du motif, genre
     */
    public void add(float x, float y, float z, float size, float turn, float seed, float wear, float heat,
                    int tint, int macro, int glow, int misc) {
        int at = count * FLOATS;
        if (at == floats.length) {
            floats = Arrays.copyOf(floats, floats.length * 2);
            ints = Arrays.copyOf(ints, ints.length * 2);
        }
        floats[at] = x;
        floats[at + 1] = y;
        floats[at + 2] = z;
        floats[at + 3] = size;
        floats[at + 4] = turn;
        floats[at + 5] = seed;
        floats[at + 6] = wear;
        floats[at + 7] = heat;
        int to = count * INTS;
        ints[to] = tint;
        ints[to + 1] = macro;
        ints[to + 2] = glow;
        ints[to + 3] = misc;
        count++;
        int kind = misc >>> 24;
        if (kind == SMOKE) {
            float near = x * x + y * y + z * z;
            if (near < size * size) {
                float share = (1f - (float) Math.sqrt(near) / size) * (tint >>> 24) / 255f * (1f - wear);
                soak(share, tint, Curves.mix(0.10f, 0.85f, daylight));
            }
        } else if (kind == ORB) {
            // la sphere mesure un peu moins que son halo ; dedans, sa lumiere est partout
            float within = 1.05f - (float) Math.sqrt(x * x + y * y + z * z) * 1.35f / size;
            if (within > 0f) {
                soak(Math.min(within * 8f, 1.6f) * Math.min(heat, 1f), tint, 0.95f);
            }
        }
    }

    private void soak(float share, int tint, float light) {
        soak += share;
        soakR += share * light * (tint & 0xFF) / 255f;
        soakG += share * light * (tint >> 8 & 0xFF) / 255f;
        soakB += share * light * (tint >> 16 & 0xFF) / 255f;
    }

    /** Quatre valeurs de 0 a 1 dans un entier, premier composant en premier en memoire. */
    public static int pack(float a, float b, float c, float d) {
        return octet(a) | octet(b) << 8 | octet(c) << 16 | octet(d) << 24;
    }

    /** Quatre valeurs de -1 a 1. */
    public static int packSigned(float a, float b, float c, float d) {
        return signed(a) | signed(b) << 8 | signed(c) << 16 | signed(d) << 24;
    }

    private static int octet(float v) {
        return (int) (Curves.unit(v) * 255f + 0.5f);
    }

    private static int signed(float v) {
        return Math.round(Curves.clamp(v, -1f, 1f) * 127f) & 0xFF;
    }
}
