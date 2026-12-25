package fr.atraxterra.ondedechoc.engine;

import java.util.Arrays;

/**
 * Les sprites a dessiner pour l'image en cours, ranges en tableaux : une bombe en pose
 * plusieurs centaines a chaque image, sans creer d'objet. Les effets passent par {@link Brush}.
 */
public final class Sprites {

    /** Une bouffee de feu, de fumee ou de poussiere. */
    public static final int PUFF = 0;
    /** L'eclair en etoile du premier instant. */
    public static final int STAR = 1;
    /** Un carre d'une seule couleur : braise ou cendre. */
    public static final int CHIP = 2;
    /** Une sphere d'energie. */
    public static final int ORB = 3;

    public static final int FLOATS = 8;
    public static final int INTS = 4;

    public float[] floats = new float[1024 * FLOATS];
    public int[] ints = new int[1024 * INTS];
    private int count;

    public int count() {
        return count;
    }

    public void clear() {
        count = 0;
    }

    /** Dans l'ordre des attributs de sprite.vsh ; la place est donnee par rapport a la camera. */
    void add(float x, float y, float z, float size, float drawing, float wear, float heat, float under,
             int tint, int macro, int look, int misc) {
        int at = count * FLOATS;
        if (at == floats.length) {
            floats = Arrays.copyOf(floats, floats.length * 2);
            ints = Arrays.copyOf(ints, ints.length * 2);
        }
        floats[at] = x;
        floats[at + 1] = y;
        floats[at + 2] = z;
        floats[at + 3] = size;
        floats[at + 4] = drawing;
        floats[at + 5] = wear;
        floats[at + 6] = heat;
        floats[at + 7] = under;
        int to = count * INTS;
        ints[to] = tint;
        ints[to + 1] = macro;
        ints[to + 2] = look;
        ints[to + 3] = misc;
        count++;
    }
}
