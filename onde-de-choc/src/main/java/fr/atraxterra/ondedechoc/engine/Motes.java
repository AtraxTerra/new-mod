package fr.atraxterra.ondedechoc.engine;

import fr.atraxterra.ondedechoc.render.Fire;

import java.util.Arrays;

/** Ce qui n'est pas filme : les halos, les etincelles et les cendres, ranges en tableaux. */
public final class Motes {

    public static final int FLOATS = 6;
    public static final int INTS = 3;

    private static final int GLOW = 0;
    private static final int STREAK = 1;
    private static final int FLAKE = 2;

    public float[] floats = new float[1024 * FLOATS];
    public int[] ints = new int[1024 * INTS];
    private int count;

    public int count() {
        return count;
    }

    public void clear() {
        count = 0;
    }

    /** Un halo de lumiere : l'eblouissement de l'objectif. {@code tone} est une couleur d'ecran. */
    public void glow(float x, float y, float z, float size, float[] tone, float power) {
        put(x, y, z, size, 0f, power, Reels.pack(tone[0], tone[1], tone[2], 1f), 0, Reels.pack(0f, 0f, 0f, GLOW / 255f));
    }

    /**
     * Un trait de feu, etire le long de sa vitesse.
     *
     * @param thin   sa demi-largeur, en blocs
     * @param length sa longueur, en largeurs
     * @param heat   de 0, eteint, a 1, blanc
     */
    public void streak(float x, float y, float z, float thin, float length, float wayX, float wayY, float wayZ, float heat, float alpha, Fire fire) {
        put(x, y, z, thin, length, heat, Reels.pack(1f, 1f, 1f, alpha), signed(wayX) | signed(wayY) << 8 | signed(wayZ) << 16,
                Reels.pack(fire.row(), 1f, 0f, STREAK / 255f));
    }

    /** Un flocon de cendre ; avec de la chaleur, une braise. */
    public void flake(float x, float y, float z, float size, float gray, float heat, float alpha, Fire fire) {
        put(x, y, z, size, 0f, heat, Reels.pack(gray, gray, gray, alpha), 0, Reels.pack(fire.row(), 1f, 0f, FLAKE / 255f));
    }

    private void put(float x, float y, float z, float size, float length, float heat, int tint, int way, int look) {
        int at = count * FLOATS;
        if (at == floats.length) {
            floats = Arrays.copyOf(floats, floats.length * 2);
            ints = Arrays.copyOf(ints, ints.length * 2);
        }
        floats[at] = x;
        floats[at + 1] = y;
        floats[at + 2] = z;
        floats[at + 3] = size;
        floats[at + 4] = length;
        floats[at + 5] = heat;
        int to = count * INTS;
        ints[to] = tint;
        ints[to + 1] = way;
        ints[to + 2] = look;
        count++;
    }

    private static int signed(float v) {
        return Math.round(Math.clamp(v, -1f, 1f) * 127f) & 0xFF;
    }
}
