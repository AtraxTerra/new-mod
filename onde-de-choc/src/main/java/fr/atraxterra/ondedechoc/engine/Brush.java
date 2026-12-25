package fr.atraxterra.ondedechoc.engine;

import fr.atraxterra.ondedechoc.render.Fire;

/** De quoi poser les sprites d'un effet : sa place, la taille de ses pixels, ses palettes, sa lumiere. */
public final class Brush {

    /** Les lignes de palette.png qui ne sont pas des feux. */
    public static final int SMOKE = 8;
    public static final int SPRAY = 9;
    public static final int ASH = 10;

    /** La taille d'un pixel est 2 puissance (code - 8), en blocs. */
    private static final int ONE = 8;

    private final Sprites sprites = new Sprites();
    private float centerX;
    private float centerY;
    private float centerZ;
    private int grain;
    private int fire;
    private float sky;
    private float lamp;

    public Sprites sprites() {
        return sprites;
    }

    /**
     * Commence un effet.
     *
     * @param ox    sa place par rapport a la camera
     * @param pixel la taille voulue de ses pixels, en blocs ; arrondie au double ou a la moitie d'un bloc
     * @param least la plus petite taille lisible a cette distance
     */
    void at(float ox, float oy, float oz, float pixel, float least, Fire fire, float sky, float lamp) {
        centerX = ox;
        centerY = oy;
        centerZ = oz;
        int code = Math.round((float) (Math.log(pixel) / Math.log(2.0))) + ONE;
        while (code < 20 && Math.scalb(1f, code - ONE) < least) {
            code++;
        }
        grain = Math.max(code, ONE - 4);
        this.fire = fire.ordinal();
        this.sky = sky;
        this.lamp = lamp;
    }

    public float pixel() {
        return Math.scalb(1f, grain - ONE);
    }

    /**
     * Une bouffee, du feu a la fumee.
     *
     * @param x       sa place par rapport au centre de l'effet
     * @param drawing un des seize dessins ; plus 16 pour le retourner
     * @param wear    0 entiere, 1 disparue : entre les deux, elle se troue
     * @param heat    0 fumee froide, 1 a blanc
     * @param under   la lueur du foyer sur ses faces a l'ombre
     * @param palette {@link #SMOKE} ou {@link #SPRAY}
     * @param base    le ton de l'ombre, de 0 sombre a 5 clair
     * @param nx      l'orientation de la masse a laquelle elle appartient ; {@code weight} dit combien elle compte
     */
    public void puff(float x, float y, float z, float size, int drawing, float wear, float heat, float under, int palette, int base,
                     float nx, float ny, float nz, float weight) {
        if (wear < 1f && size > 0f) {
            sprites.add(centerX + x, centerY + y, centerZ + z, size, drawing, wear, heat, under, 0,
                    direction(nx, ny, nz, weight), look(palette, base, 0), misc(Sprites.PUFF));
        }
    }

    /** Une bouffee de poussiere, a la couleur du sol. */
    public void dust(float x, float y, float z, float size, int drawing, float wear, float under, Ground ground,
                     float nx, float ny, float nz, float weight) {
        if (wear < 1f && size > 0f) {
            sprites.add(centerX + x, centerY + y, centerZ + z, size, drawing, wear, 0f, under, pack(ground.r, ground.g, ground.b, 1f),
                    direction(nx, ny, nz, weight), look(SMOKE, 2, 0), misc(Sprites.PUFF));
        }
    }

    /** @param heart le rayon du coeur, en part du rayon des pointes */
    public void star(float x, float y, float z, float size, float heart, int points, int seed) {
        sprites.add(centerX + x, centerY + y, centerZ + z, size, seed, heart, 0f, 0f, 0, 0, look(SMOKE, 0, points), misc(Sprites.STAR));
    }

    /** Une braise ; {@code heat} descend de 1 a 0. */
    public void ember(float x, float y, float z, int pixels, float heat) {
        sprites.add(centerX + x, centerY + y, centerZ + z, pixels * pixel() * 0.5f, 0f, 0f, Math.max(heat, 0.13f), 0f, 0, 0,
                look(SMOKE, 0, 0), misc(Sprites.CHIP));
    }

    /** Une goutte d'eau, d'un ton de la palette. */
    public void drop(float x, float y, float z, int pixels, int tone) {
        sprites.add(centerX + x, centerY + y, centerZ + z, pixels * pixel() * 0.5f, 0f, 0f, 0f, 0f, 0, 0, look(SPRAY, tone, 0), misc(Sprites.CHIP));
    }

    /** Un flocon de cendre, a sa propre place : il tombe autour de la camera, pas autour de la bombe. */
    public void ash(float x, float y, float z, float size, int tone, float heat) {
        int wide = pack(sky, lamp, 0f, 0f) | (ONE - 5) << 16 | Sprites.CHIP << 24;
        sprites.add(x, y, z, size, 0f, 0f, heat, 0f, 0, 0, look(ASH, tone, 0), wide);
    }

    /**
     * Une sphere d'energie.
     *
     * @param hollow on ne voit que ses eclairs et son bord
     * @param tint   sa couleur si elle change, sinon 0 pour celle de sa palette
     */
    public void orb(float size, float turn, float boil, boolean hollow, int tint) {
        sprites.add(centerX, centerY, centerZ, size, turn, 0f, boil, hollow ? 1f : 0f, tint, 0, look(SMOKE, 0, 0), misc(Sprites.ORB));
    }

    private int look(int palette, int base, int points) {
        return fire | palette << 8 | base << 16 | points << 24;
    }

    private int misc(int kind) {
        return pack(sky, lamp, 0f, 0f) | grain << 16 | kind << 24;
    }

    /** Quatre valeurs de 0 a 1 dans un entier, premier composant en premier en memoire. */
    public static int pack(float a, float b, float c, float d) {
        return octet(a) | octet(b) << 8 | octet(c) << 16 | octet(d) << 24;
    }

    private static int direction(float x, float y, float z, float weight) {
        float length = (float) Math.sqrt(x * x + y * y + z * z) + 1.0e-5f;
        return signed(x / length) | signed(y / length) << 8 | signed(z / length) << 16 | signed(weight) << 24;
    }

    private static int octet(float v) {
        return (int) (Curves.unit(v) * 255f + 0.5f);
    }

    private static int signed(float v) {
        return Math.round(Curves.clamp(v, -1f, 1f) * 127f) & 0xFF;
    }
}
