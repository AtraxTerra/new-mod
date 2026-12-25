package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.client.Glare;
import fr.atraxterra.ondedechoc.client.Shake;
import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.engine.Effect;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Frame;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.engine.Rng;
import fr.atraxterra.ondedechoc.render.Film;
import fr.atraxterra.ondedechoc.render.Fire;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;

/**
 * Une explosion d'energie (schrabidium, solinium, antimatiere) : une sphere de plasma qui
 * enfle, parcourue de filaments, puis s'effondre d'un coup sur elle-meme et lache son onde.
 */
public final class Orb extends Effect {

    private static final int SPARK = 5;
    private static final int DUST = 5;
    private static final Fire[] RAINBOW = {Fire.SPARK, Fire.SCHRAB, Fire.BALE, Fire.PLAIN, Fire.AMAT};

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
                boolean ghost, @Nullable Driver driver) {
        super(level, x, y, z);
        this.driver = driver;
        this.ghost = ghost;
        this.radius = radius;
        this.rise = rise;
        this.fall = fall;
        this.tail = 3.2f * Math.max(1f, (float) Math.sqrt(radius / 9f));
        this.fire = fire;
        this.rainbow = rainbow;
        this.ground = new Ground(level, x, y, z, radius + 4f, radius * 4f, 48, 16);
        Rng rng = new Rng(Double.doubleToLongBits(x * 13 + z) ^ Double.doubleToLongBits(y));
        sparks = new float[Math.round(Curves.clamp(60 + radius * 5f, 60, 320)) * SPARK];
        for (int i = 0; i < sparks.length; i += SPARK) {
            float up = rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            sparks[i] = Curves.cos(angle) * flat;
            sparks[i + 1] = up;
            sparks[i + 2] = Curves.sin(angle) * flat;
            sparks[i + 3] = rng.range(0.35f, 1.2f);
            sparks[i + 4] = rng.unit();
        }
        dusts = new float[ground.near() && !ghost ? Math.round(Curves.clamp(14 + radius * 0.35f, 14, 34)) * DUST : 0];
        for (int i = 0; i < dusts.length; i += DUST) {
            dusts[i] = (i / (float) dusts.length + rng.signed() * 0.02f) * 6.2832f;
            dusts[i + 1] = rng.range(0.85f, 1.1f);
            dusts[i + 2] = rng.range(0.7f, 1.35f);
            dusts[i + 3] = rng.unit();
            dusts[i + 4] = rng.range(0.7f, 1.1f);
        }
    }

    /**
     * @param radius   le rayon atteint par la sphere, en blocs
     * @param rise     le temps pour l'atteindre, en secondes
     * @param fall     le temps de l'effondrement, en secondes
     */
    public static void start(ClientLevel level, double x, double y, double z, float radius, float rise, float fall, Fire fire, boolean rainbow) {
        launch(new Orb(level, x, y, z, Curves.clamp(radius, 1f, 260f), rise, fall, fire, rainbow, false, null));
    }

    /** Une sphere qui suit une entite de NTM ou de Leafia, jusqu'a ce que celle-ci ait fini. */
    public static void follow(ClientLevel level, double x, double y, double z, float radius, Fire fire, boolean rainbow, boolean ghost, Driver driver) {
        float size = Curves.clamp(radius, 1f, 260f);
        launch(new Orb(level, x, y, z, size, Float.MAX_VALUE, 0.16f + (float) Math.sqrt(size) * 0.025f, fire, rainbow, ghost, driver));
    }

    private static void launch(Orb orb) {
        Engine.add(orb);
        double x = orb.x;
        double y = orb.y;
        double z = orb.z;
        float radius = orb.radius;
        Fire fire = orb.fire;
        Glare.from(x, y, z, Curves.unit(0.10f + radius * 0.008f) * (orb.ghost ? 0.4f : 1f), 40f + radius * 6f, 0.5f, tint(fire));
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
        float[] tone = {r, g, b};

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
                float[] body = {r * 0.12f, g * 0.12f, b * 0.12f};
                boolean flip = radius * 0.013f % 1f < 0.5f;
                float clear = ghost ? 0.30f * power : 1f;
                float heat = (ghost ? 0.25f : 0.9f) * power;
                float turn = t * 1.6f;
                Fire first = rainbow ? RAINBOW[(int) turn % RAINBOW.length] : fire;
                frame.reels.ball(Film.PLASMA, ox, oy, oz, size * tremble, boil(t, size), flip, body, clear, heat, first);
                if (rainbow) {
                    // la couleur suivante monte par-dessus la premiere
                    frame.reels.ball(Film.PLASMA, ox, oy, oz, size * tremble, boil(t, size), flip, body, turn % 1f, heat, RAINBOW[((int) turn + 1) % RAINBOW.length]);
                }
                frame.glows.glow(ox, oy, oz, size * 2.2f, tone, 0.12f * power);
            }
            frame.light(x, y, z, size, tone, 7f * power);
            if (!ghost) {
                drawPull(frame, t, ox, oy, oz, size, closing);
            }
            return;
        }

        if (ghost) {
            return;
        }
        float since = t - end;
        float flash = Curves.pulse(since, 0.02f, 0.10f + radius * 0.002f);
        float ember = Curves.pulse(since, 0.05f, 0.35f + radius * 0.008f);
        frame.light(x, y + radius * 0.3f, z, radius * 0.8f, tone, flash * 28f + ember * 5f);
        if (flash > 0.01f) {
            frame.glows.glow(ox, oy, oz, radius * (0.9f + since * 5f), Tones.pale(tone, 0.6f), flash * 3f);
        }
        float front = 1f + since * (70f + radius * 0.8f);
        float reach = 30f + radius * 6f;
        if (front < reach) {
            float left = 1f - front / reach;
            frame.shock(x, y, z, front, 1.2f + radius * 0.06f, 0.030f * (float) Math.pow(left, 1.4));
        }
        drawSparks(frame, since, ox, oy, oz);
        drawDust(frame, since, ox, oy, oz);
    }

    /** Le film de la boule va et vient : une grosse boule bout plus lentement. */
    private float boil(float t, float size) {
        float length = Math.max(Film.PLASMA.length(), 0.1f);
        float s = t * 0.8f / Math.max(1f, (float) Math.sqrt(size / 6f)) % (2f * length);
        return s < length ? s : 2f * length - s;
    }

    /** Pendant l'effondrement, l'air est aspire : des traits filent vers le centre. */
    private void drawPull(Frame frame, float t, float ox, float oy, float oz, float size, float closing) {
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
            frame.sparks.streak(ox + sparks[i] * far, oy + sparks[i + 1] * far, oz + sparks[i + 2] * far, thin, Curves.clamp(radius * 0.09f / thin, 3f, 60f),
                    -sparks[i], -sparks[i + 1], -sparks[i + 2], 0.55f + 0.3f * way, fade, fire);
        }
    }

    private void drawSparks(Frame frame, float since, float ox, float oy, float oz) {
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
            frame.sparks.streak(ox + sparks[i] * went, oy + py, oz + sparks[i + 2] * went, thin, Curves.clamp(now * 0.040f / thin, 2f, 60f), sparks[i], sparks[i + 1], sparks[i + 2],
                    0.35f + 0.6f * left, Curves.unit(left * 2.2f) * (0.7f + 0.3f * Curves.sin(since * 55f + i)), fire);
        }
    }

    private void drawDust(Frame frame, float since, float ox, float oy, float oz) {
        float[] soil = {ground.r, ground.g, ground.b};
        for (int i = 0; i < dusts.length; i += DUST) {
            float s = since / Math.max(1f, (float) Math.sqrt(radius / 9f)) * dusts[i + 4];
            float out = radius * (0.5f + 2.1f * dusts[i + 1] * Curves.drag(since, 1.5f));
            float up = ground.height(dusts[i], out) - (float) y;
            frame.reels.add(Film.DUST, ox + Curves.cos(dusts[i]) * out, oy + up, oz + Curves.sin(dusts[i]) * out, (0.8f + radius * 0.24f) * dusts[i + 2],
                    0.12f + s, dusts[i + 3] < 0.5f, 0f, 0f, soil, soil, 0.75f * (1f - Curves.smooth(1.0f, 3.0f, s)), 0f, fire, 1f, 0f);
        }
    }
}
