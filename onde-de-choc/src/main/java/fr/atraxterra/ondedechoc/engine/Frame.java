package fr.atraxterra.ondedechoc.engine;

import fr.atraxterra.ondedechoc.render.Fire;

/** Une image : la camera, et ce que les effets en cours y posent. */
public final class Frame {

    public static final int MAX_LIGHTS = 8;

    /** Les dessins changent douze fois par seconde, comme une animation faite a la main ; les places, elles, glissent. */
    private static final float BEAT = 12f;

    public double camX;
    public double camY;
    public double camZ;
    private float aheadX;
    private float aheadY;
    private float aheadZ;
    /** La taille d'un pixel de l'ecran a un bloc de distance. */
    private float pixel;
    /** La part des sprites a poser quand beaucoup d'explosions se croisent. */
    public float share = 1f;

    private final Brush brush = new Brush();

    /** x, y, z, portee, puis r, g, b, et un reste a zero. */
    public final float[] lights = new float[MAX_LIGHTS * 8];
    public int lightCount;

    public void begin(double x, double y, double z, float pixel, float share) {
        camX = x;
        camY = y;
        camZ = z;
        this.pixel = pixel;
        this.share = share;
        brush.sprites().clear();
        lightCount = 0;
    }

    public Sprites sprites() {
        return brush.sprites();
    }

    public static float beat(float t) {
        return (float) Math.floor(t * BEAT) / BEAT;
    }

    /** Le pinceau d'un effet, pose a sa place dans le monde. */
    public Brush brush(double x, double y, double z, float grain, Fire fire, float sky, float lamp) {
        float ox = (float) (x - camX);
        float oy = (float) (y - camY);
        float oz = (float) (z - camZ);
        // au loin, les pixels grossissent : jamais plus fins que deux pixels de l'ecran
        float least = 1.8f * pixel * (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
        brush.at(ox, oy, oz, grain, least, fire, sky, lamp);
        return brush;
    }

    /** La direction du regard, pour ne pas poser les sprites d'une explosion qu'on a dans le dos. */
    public void looking(float x, float y, float z) {
        aheadX = x;
        aheadY = y;
        aheadZ = z;
    }

    /** Une explosion entierement derriere la camera : sa lumiere compte encore, pas sa fumee. */
    public boolean behind(double x, double y, double z, float reach) {
        return (x - camX) * aheadX + (y - camY) * aheadY + (z - camZ) * aheadZ < -reach;
    }

    public boolean empty() {
        return brush.sprites().count() == 0 && lightCount == 0;
    }

    /** Une lumiere sur le terrain ; si la place manque, la plus faible cede. */
    public void light(double x, double y, double z, float reach, Fire fire, float force) {
        float r = fire.red * force;
        float g = fire.green * force;
        float b = fire.blue * force;
        if (reach <= 0f || force < 0.01f) {
            return;
        }
        int slot = lightCount;
        if (slot == MAX_LIGHTS) {
            float weakest = strength(r, g, b, reach);
            slot = -1;
            for (int i = 0; i < MAX_LIGHTS; i++) {
                int at = i * 8;
                float other = strength(lights[at + 4], lights[at + 5], lights[at + 6], lights[at + 3]);
                if (other < weakest) {
                    weakest = other;
                    slot = i;
                }
            }
            if (slot < 0) {
                return;
            }
        } else {
            lightCount++;
        }
        int at = slot * 8;
        lights[at] = (float) (x - camX);
        lights[at + 1] = (float) (y - camY);
        lights[at + 2] = (float) (z - camZ);
        lights[at + 3] = reach;
        lights[at + 4] = r;
        lights[at + 5] = g;
        lights[at + 6] = b;
        lights[at + 7] = 0f;
    }

    private static float strength(float r, float g, float b, float reach) {
        return Math.max(r, Math.max(g, b)) * reach;
    }
}
