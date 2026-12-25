package fr.atraxterra.ondedechoc.engine;

import fr.atraxterra.ondedechoc.render.Film;
import fr.atraxterra.ondedechoc.render.Fire;

import java.util.Arrays;

/** Les images de films a poser dans l'image en cours, rangees en tableaux. */
public final class Reels {

    public static final int FLOATS = 13;
    public static final int INTS = 3;

    public float[] floats = new float[256 * FLOATS];
    public int[] ints = new int[256 * INTS];
    public Film[] films = new Film[256];
    private int count;

    public int count() {
        return count;
    }

    public void clear() {
        count = 0;
    }

    /**
     * @param x      le pied de l'explosion, par rapport a la camera
     * @param radius ce que vaut un rayon du film, en blocs
     * @param t      l'instant du film, en secondes de simulation
     * @param flip   retourne en miroir
     * @param leanX  ce que le vent a pousse le haut du cadre, en blocs
     * @param smoke  couleur de la fumee ; {@code dust} celle de la terre, de 0 a 1 par composante
     * @param clear  opacite, de 0 a 1
     * @param heat   la force du feu : 1 normale, 0 pour ne garder que la fumee
     */
    public void add(Film film, float x, float y, float z, float radius, float t, boolean flip, float leanX, float leanZ,
                    float[] smoke, float[] dust, float clear, float heat, Fire fire, float sky, float lamp) {
        put(film, x, y, z, radius, t, flip ? -1f : 1f, leanX, leanZ, smoke, dust, clear, heat, fire, sky, lamp);
    }

    /** Une explosion en plein ciel : (x, y, z) est son centre. */
    public void aloft(Film film, float x, float y, float z, float radius, float t, boolean flip, float leanX, float leanZ,
                      float[] smoke, float clear, float heat, Fire fire, float sky, float lamp) {
        put(film, x, y, z, radius, t, flip ? -2f : 2f, leanX, leanZ, smoke, smoke, clear, heat, fire, sky, lamp);
    }

    /** Une boule de plasma : {@code radius} est le sien, et (x, y, z) son centre. */
    public void ball(Film film, float x, float y, float z, float radius, float t, boolean flip, float[] body, float clear, float heat, Fire fire) {
        put(film, x, y, z, radius, t, flip ? -3f : 3f, 0f, 0f, body, body, clear, heat, fire, 1f, 0f);
    }

    private void put(Film film, float x, float y, float z, float radius, float t, float side, float leanX, float leanZ,
                     float[] smoke, float[] dust, float clear, float heat, Fire fire, float sky, float lamp) {
        if (!film.ready() || clear <= 0.004f) {
            return;
        }
        int at = count * FLOATS;
        if (at == floats.length) {
            floats = Arrays.copyOf(floats, floats.length * 2);
            ints = Arrays.copyOf(ints, ints.length * 2);
            films = Arrays.copyOf(films, films.length * 2);
        }
        float frame = film.at(t);
        int first = (int) frame;
        int last = film.frames - 1;
        float a = film.scale(first);
        float b = film.scale(Math.min(first + 1, last));
        // le cadre tient les deux images qu'on melange
        float size = Math.max(a, b);
        floats[at] = x;
        floats[at + 1] = y;
        floats[at + 2] = z;
        floats[at + 3] = radius * film.wide * size * 0.5f;
        floats[at + 4] = frame;
        floats[at + 5] = side;
        floats[at + 6] = leanX * size;
        floats[at + 7] = leanZ * size;
        floats[at + 8] = size / a;
        floats[at + 9] = size / b;
        floats[at + 10] = film.side;
        floats[at + 11] = film.low / film.wide;
        floats[at + 12] = film.flow;
        int to = count * INTS;
        ints[to] = pack(smoke[0], smoke[1], smoke[2], clear);
        ints[to + 1] = pack(dust[0], dust[1], dust[2], heat * 0.25f);
        ints[to + 2] = pack(fire.row(), sky, lamp, last / 255f);
        films[count] = film;
        count++;
    }

    /** Quatre valeurs de 0 a 1 dans un entier, la premiere en premier en memoire. */
    static int pack(float a, float b, float c, float d) {
        return octet(a) | octet(b) << 8 | octet(c) << 16 | octet(d) << 24;
    }

    private static int octet(float v) {
        return Math.round(Math.clamp(v, 0f, 1f) * 255f);
    }
}
