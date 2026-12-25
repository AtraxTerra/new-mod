package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.client.Glare;
import fr.atraxterra.ondedechoc.client.Shake;
import fr.atraxterra.ondedechoc.client.Sounds;
import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.engine.Effect;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Frame;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.engine.Puffs;
import fr.atraxterra.ondedechoc.engine.Rng;
import fr.atraxterra.ondedechoc.render.Fire;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;

/**
 * Une explosion d'energie (schrabidium, solinium, antimatiere) : une sphere de plasma qui
 * enfle, parcourue de filaments, puis s'effondre d'un coup sur elle-meme et lache son onde.
 */
public final class Orb extends Effect {

    private static final int SPARK = 6;
    private static final int DUST = 5;

    private final float radius;
    /** Le temps de croissance, puis celui de l'effondrement, en secondes. */
    private float rise;
    private final float fall;
    private final float tail;
    /** La sphere du jeu que celle-ci suit, ou null si elle va seule. */
    private final @Nullable Driver driver;
    /** Une onde electromagnetique : une bulle pale qui s'eteint, sans s'effondrer. */
    private final boolean ghost;
    private float before;
    private float now;
    private final Fire fire;
    private final boolean rainbow;
    private final Ground ground;
    private final float[] sparks;
    private final float[] dusts;
    private boolean burst;

    /** Ce que dit l'entite d'origine : son rayon du moment, ou un nombre negatif quand elle a fini de grandir. */
    @FunctionalInterface
    public interface Driver {
        float radius();
    }

    private Orb(ClientLevel level, double x, double y, double z, float radius, float rise, float fall, Fire fire, boolean rainbow,
                boolean ghost, @Nullable Driver driver, int startAge) {
        super(level, x, y, z);
        this.driver = driver;
        this.ghost = ghost;
        this.age = startAge;
        this.radius = radius;
        this.rise = rise;
        this.fall = fall;
        this.tail = 1.4f + radius * 0.045f;
        this.fire = fire;
        this.rainbow = rainbow;
        this.ground = new Ground(level, x, y, z, radius + 4f, radius * 4f, 48, 16);
        Rng rng = new Rng(Double.doubleToLongBits(x * 13 + z) ^ Double.doubleToLongBits(y));
        float many = Settings.quality().detail;
        sparks = new float[Math.round(Curves.clamp(60 + radius * 5f, 60, 320) * many) * SPARK];
        for (int i = 0; i < sparks.length; i += SPARK) {
            float up = rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            sparks[i] = Curves.cos(angle) * flat;
            sparks[i + 1] = up;
            sparks[i + 2] = Curves.sin(angle) * flat;
            sparks[i + 3] = rng.range(0.35f, 1.2f);
            sparks[i + 4] = rng.unit();
            sparks[i + 5] = rng.unit();
        }
        dusts = new float[ground.near() ? Math.round(Curves.clamp(50 + radius * 5f, 50, 340) * many) * DUST : 0];
        for (int i = 0; i < dusts.length; i += DUST) {
            dusts[i] = (i / (float) dusts.length + rng.signed() * 0.02f) * 6.2832f * 3f;
            // surtout au front : la couronne doit se lire d'un trait, pas en flocons
            dusts[i + 1] = rng.unit() < 0.72f ? rng.range(0.80f, 1f) : rng.range(0.30f, 0.80f);
            dusts[i + 2] = rng.range(0.7f, 1.35f);
            dusts[i + 3] = rng.unit();
            dusts[i + 4] = rng.range(0.6f, 1f);
        }
    }

    /**
     * @param radius   le rayon atteint par la sphere, en blocs
     * @param rise     le temps pour l'atteindre, en secondes
     * @param fall     le temps de l'effondrement, en secondes
     * @param startAge l'age, en vingtiemes de seconde, si elle est prise en route
     */
    public static void start(ClientLevel level, double x, double y, double z, float radius, float rise, float fall, Fire fire, boolean rainbow, int startAge) {
        launch(new Orb(level, x, y, z, Curves.clamp(radius, 1f, 260f), rise, fall, fire, rainbow, false, null, startAge), rise + fall);
    }

    /**
     * Une sphere qui suit une entite de NTM ou de Leafia.
     *
     * @param radius  le rayon qu'elle doit atteindre
     * @param seconds le temps qu'elle devrait mettre, pour le son
     */
    public static void follow(ClientLevel level, double x, double y, double z, float radius, float seconds, Fire fire, boolean rainbow,
                              boolean ghost, Driver driver) {
        float size = Curves.clamp(radius, 1f, 260f);
        launch(new Orb(level, x, y, z, size, Float.MAX_VALUE, 0.16f + (float) Math.sqrt(size) * 0.025f, fire, rainbow, ghost, driver, 0), seconds);
    }

    private static void launch(Orb orb, float seconds) {
        Engine.add(orb);
        double x = orb.x;
        double y = orb.y;
        double z = orb.z;
        float radius = orb.radius;
        Fire fire = orb.fire;
        if (orb.age < 10) {
            Glare.from(x, y, z, Curves.unit(0.12f + radius * 0.010f) * (orb.ghost ? 0.4f : 1f), 40f + radius * 6f, 0.5f, tint(fire));
            if (seconds > 0.45f) {
                Sounds.charge(x, y, z, radius, seconds);
            }
        }
    }

    private static int tint(Fire fire) {
        float[] c = Tones.of(fire);
        return Math.round(Curves.mix(c[0], 1f, 0.6f) * 255f) << 16 | Math.round(Curves.mix(c[1], 1f, 0.6f) * 255f) << 8 | Math.round(Curves.mix(c[2], 1f, 0.6f) * 255f);
    }

    @Override
    public void tick() {
        super.tick();
        float t = age / 20f;
        if (driver != null && rise == Float.MAX_VALUE) {
            before = now;
            float wanted = driver.radius();
            if (wanted < 0f) {
                before = now;
                rise = t;
            } else {
                now = Math.min(wanted, radius);
            }
        }
        if (!burst && t >= rise + fall) {
            burst = true;
            if (!ghost && t < rise + fall + 1f) {
                Sounds.discharge(x, y, z, radius);
                Shake.from(x, y, z, Curves.unit(0.35f + radius * 0.012f), 30f + radius * 6f, 0.5f + radius * 0.02f);
                Glare.from(x, y, z, Curves.unit(0.20f + radius * 0.012f), 40f + radius * 6f, 0.5f + radius * 0.01f, tint(fire));
            }
        }
    }

    @Override
    public boolean done() {
        return age / 20f > rise + fall + (ghost ? 0f : tail);
    }

    @Override
    public void draw(Frame frame, float t) {
        float ox = (float) (x - frame.camX);
        float oy = (float) (y - frame.camY);
        float oz = (float) (z - frame.camZ);
        float[] c = Tones.of(fire);
        float r = c[0];
        float g = c[1];
        float b = c[2];
        if (rainbow) {
            float hue = t * 2.4f;
            r = 0.55f + 0.45f * Curves.sin(hue);
            g = 0.55f + 0.45f * Curves.sin(hue + 2.094f);
            b = 0.55f + 0.45f * Curves.sin(hue + 4.189f);
        }
        int row = Puffs.pack(r, g, b, fire.row());

        float end = rise + fall;
        if (t < end) {
            float closing = t < rise ? 0f : (t - rise) / fall;
            float grown;
            if (driver != null) {
                grown = Curves.mix(before, now, Curves.unit(t * 20f - age)) / radius;
            } else {
                grown = t < rise ? 1f - (float) Math.pow(1f - t / rise, 1.7) : 1f;
            }
            float size = radius * grown * (ghost ? 1f + 0.1f * closing : 1f - closing * closing * closing);
            float tremble = 1f + 0.012f * Curves.sin(t * 57f) + 0.010f * Curves.sin(t * 91f);
            float power = ghost ? 0.55f * (1f - closing) * (1f - 0.55f * grown) : 0.75f + 0.55f * closing + 0.5f * Curves.unit(1f - t * 6f);
            if (size > 0.05f) {
                // la sphere depasse un peu son rayon : son halo deborde
                frame.puffs.add(ox, oy, oz, size * tremble * 1.35f, t * (0.5f + 2.5f * closing), Curves.unit(radius * 0.013f % 1f), 0f, power,
                        Puffs.pack(r, g, b, 1f), 0, row, Puffs.pack(1f, ghost ? 0f : 1f, rainbow ? 1f : 0f, Puffs.ORB / 255f));
                frame.puffs.add(ox, oy, oz, size * 2.6f, 0f, 0f, 0f, 0.22f * power, Puffs.pack(r, g, b, 1f), 0, row, Puffs.pack(1f, 1f, 0f, Puffs.GLOW / 255f));
            }
            frame.light(x, y, z, size * 3.4f + 12f, r * 3.6f * power, g * 3.6f * power, b * 3.6f * power);
            if (!ghost) {
                drawPull(frame, t, ox, oy, oz, size, closing, row);
            }
            return;
        }

        if (ghost) {
            return;
        }
        float since = t - end;
        float flash = Curves.pulse(since, 0.02f, 0.10f + radius * 0.002f);
        float ember = Curves.pulse(since, 0.05f, 0.35f + radius * 0.008f);
        frame.light(x, y, z, 14f + radius * 4.5f, r * (flash * 7f + ember * 2f), g * (flash * 7f + ember * 2f), b * (flash * 7f + ember * 2f));
        if (flash > 0.01f) {
            frame.puffs.add(ox, oy, oz, radius * (0.9f + since * 5f), 0f, 0f, 0f, flash * 3f,
                    Puffs.pack(Curves.mix(r, 1f, 0.6f), Curves.mix(g, 1f, 0.6f), Curves.mix(b, 1f, 0.6f), 1f), 0, row, Puffs.pack(1f, 1f, 0f, Puffs.GLOW / 255f));
        }
        float front = 1f + since * (70f + radius * 0.8f);
        float reach = 30f + radius * 6f;
        if (front < reach) {
            float left = 1f - front / reach;
            frame.shock(x, y, z, front, 1.2f + radius * 0.06f, 0.040f * (float) Math.pow(left, 1.4), 0.10f * left);
        }
        drawSparks(frame, since, ox, oy, oz, row);
        drawDust(frame, since, ox, oy, oz, r, g, b, flash + ember * 0.5f, row);
    }

    /** Pendant l'effondrement, l'air est aspire : des traits filent vers le centre. */
    private void drawPull(Frame frame, float t, float ox, float oy, float oz, float size, float closing, int row) {
        float show = driver != null ? Curves.smooth(0.3f, 1f, size / radius) + closing : Curves.smooth(rise * 0.35f, rise, t);
        if (show <= 0f) {
            return;
        }
        for (int i = 0; i < sparks.length; i += SPARK * 2) {
            float way = sparks[i + 4] + t * (0.9f + sparks[i + 3]) * (0.6f + 2f * closing);
            way -= (float) Math.floor(way);
            float far = size + radius * 1.1f * (1f - way) * (1f - way) + 0.5f;
            float thin = 0.02f + radius * 0.0016f;
            float fade = Curves.unit(show) * Curves.unit(way * 4f) * 0.9f;
            frame.sparks.add(ox + sparks[i] * far, oy + sparks[i + 1] * far, oz + sparks[i + 2] * far, thin,
                    Curves.clamp(radius * 0.09f / thin, 3f, 60f), sparks[i + 5], 0f, 0.55f + 0.3f * way, Puffs.pack(1f, 1f, 1f, fade),
                    Puffs.packSigned(-sparks[i], -sparks[i + 1], -sparks[i + 2], 0f), row, Puffs.pack(1f, 1f, 0f, Puffs.STREAK / 255f));
        }
    }

    private void drawSparks(Frame frame, float since, float ox, float oy, float oz, int row) {
        for (int i = 0; i < sparks.length; i += SPARK) {
            float end = tail * (0.30f + 0.70f * sparks[i + 4]);
            if (since > end) {
                continue;
            }
            float brake = 1.9f;
            float speed = (10f + radius * 2.8f) * sparks[i + 3];
            float went = speed * Curves.drag(since, brake) / brake;
            float now = speed * (float) Math.exp(-brake * since);
            float py = sparks[i + 1] * went - 2.2f * since * since;
            if (ground.near() && py + y < ground.floor) {
                continue;
            }
            float left = 1f - since / end;
            float thin = 0.025f + radius * 0.0018f;
            frame.sparks.add(ox + sparks[i] * went, oy + py, oz + sparks[i + 2] * went, thin, Curves.clamp(now * 0.040f / thin, 2f, 60f),
                    sparks[i + 5], 0f, 0.35f + 0.6f * left, Puffs.pack(1f, 1f, 1f, Curves.unit(left * 2.2f) * (0.7f + 0.3f * Curves.sin(since * 55f + i))),
                    Puffs.packSigned(sparks[i], sparks[i + 1], sparks[i + 2], 0f), row, Puffs.pack(1f, 1f, 0f, Puffs.STREAK / 255f));
        }
    }

    private void drawDust(Frame frame, float since, float ox, float oy, float oz, float r, float g, float b, float lit, int row) {
        for (int i = 0; i < dusts.length; i += DUST) {
            float end = (2.2f + tail) * dusts[i + 4];
            float out = radius * (0.5f + 2.4f * dusts[i + 1] * Curves.drag(since, 1.5f));
            float size = (1.4f + radius * 0.21f * Curves.drag(since, 1.3f)) * dusts[i + 2];
            float cosA = Curves.cos(dusts[i]);
            float sinA = Curves.sin(dusts[i]);
            float up = ground.height(dusts[i], out) - (float) y + size * 0.4f;
            float old = Curves.unit(since / end);
            float fade = Curves.unit(since / 0.08f) * (1f - Curves.smooth(0.10f, 1f, old)) * 0.46f;
            float warm = lit * 0.45f;
            frame.puffs.add(ox + cosA * out, oy + up, oz + sinA * out, size, dusts[i + 3] * 6.28f, dusts[i + 3], 0.20f + 0.6f * old, 0f,
                    Puffs.pack(ground.r, ground.g, ground.b, fade), Puffs.packSigned(cosA * 0.5f, 0.85f, sinA * 0.5f, 0.3f),
                    Puffs.pack(r * warm, g * warm, b * warm, fire.row()), Puffs.pack(1f, 0f, 0.55f, 0f));
        }
    }
}
