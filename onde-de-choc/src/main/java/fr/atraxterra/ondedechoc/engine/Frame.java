package fr.atraxterra.ondedechoc.engine;

/**
 * Une image : la camera, et ce que les effets en cours y posent. Les places donnees par
 * les effets sont en coordonnees du monde ; elles sont ramenees a la camera ici.
 */
public final class Frame {

    public static final int MAX_LIGHTS = 8;
    public static final int MAX_SHOCKS = 8;

    public double camX;
    public double camY;
    public double camZ;
    private float aheadX;
    private float aheadY;
    private float aheadZ;
    /** L'heure de l'image, en secondes, pour le vent et le fremissement des motifs. */
    public float time;
    /** La part des bouffees a dessiner selon la qualite choisie. */
    public float detail = 1f;

    public final Puffs puffs = new Puffs();
    /** Etincelles, braises et cendres. */
    public final Puffs sparks = new Puffs();

    /** x, y, z, portee, puis r, g, b, et un reste a zero. */
    public final float[] lights = new float[MAX_LIGHTS * 8];
    public int lightCount;

    /** x, y, z, rayon, puis epaisseur, force, blancheur, et un reste a zero. */
    public final float[] shocks = new float[MAX_SHOCKS * 8];
    public int shockCount;

    public void begin(double x, double y, double z, float seconds, float wanted, float daylight) {
        camX = x;
        camY = y;
        camZ = z;
        time = seconds;
        detail = wanted;
        puffs.clear(daylight);
        sparks.clear(daylight);
        lightCount = 0;
        shockCount = 0;
    }

    /** La direction du regard, pour ne pas placer la fumee d'une explosion qu'on a dans le dos. */
    public void looking(float x, float y, float z) {
        aheadX = x;
        aheadY = y;
        aheadZ = z;
    }

    /** Une explosion entierement derriere la camera : sa lumiere compte encore, pas sa fumee. */
    public boolean behind(float x, float y, float z, float reach) {
        return x * aheadX + y * aheadY + z * aheadZ < -reach;
    }

    public boolean empty() {
        return puffs.count() == 0 && sparks.count() == 0 && lightCount == 0 && shockCount == 0;
    }

    /** Une lumiere sur le terrain ; si la place manque, la plus faible cede. */
    public void light(double x, double y, double z, float reach, float r, float g, float b) {
        if (reach <= 0f || Math.max(r, Math.max(g, b)) < 0.004f) {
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

    /** Une onde dans l'air : une bulle qui devie la lumiere sur son bord. */
    public void shock(double x, double y, double z, float radius, float width, float force, float mist) {
        if (shockCount == MAX_SHOCKS || radius <= 0f || force < 0.001f && mist < 0.004f) {
            return;
        }
        int at = shockCount++ * 8;
        shocks[at] = (float) (x - camX);
        shocks[at + 1] = (float) (y - camY);
        shocks[at + 2] = (float) (z - camZ);
        shocks[at + 3] = radius;
        shocks[at + 4] = width;
        shocks[at + 5] = force;
        shocks[at + 6] = mist;
        shocks[at + 7] = 0f;
    }
}
