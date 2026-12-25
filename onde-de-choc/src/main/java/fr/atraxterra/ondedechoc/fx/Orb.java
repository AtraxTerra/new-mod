package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.client.Glare;
import fr.atraxterra.ondedechoc.client.Shake;
import fr.atraxterra.ondedechoc.engine.Brush;
import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.engine.Effect;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Frame;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.engine.Rng;
import fr.atraxterra.ondedechoc.render.Fire;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Une explosion d'energie (schrabidium, solinium, antimatiere) : une sphere qui enfle,
 * parcourue d'eclairs, puis s'effondre d'un coup et souffle la poussiere autour d'elle.
 */
public final class Orb extends Effect {

    private record Chip(float dx, float dy, float dz, float speed, float phase) {
    }

    private record Dust(float angle, float out, float size, int drawing, float end) {
    }

    private final float radius;
    /** Le temps de croissance, puis celui de l'effondrement, en secondes. */
    private float rise;
    private final float fall;
    private final float tail;
    /** La sphere du jeu que celle-ci suit, ou null si elle va seule. */
    private final @Nullable Driver driver;
    /** Une onde electromagnetique : une bulle vide qui s'eteint, sans s'effondrer. */
    private final boolean ghost;
    private final Fire fire;
    private final boolean rainbow;
    private final Ground ground;
    private final List<Chip> chips = new ArrayList<>();
    private final List<Dust> dusts = new ArrayList<>();
    private float before;
    private float now;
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
        this.tail = 1.6f + radius * 0.05f;
        this.fire = fire;
        this.rainbow = rainbow;
        this.ground = new Ground(level, x, y, z, radius + 4f, radius * 4f, 48, 16);
        Rng rng = new Rng(Double.doubleToLongBits(x * 13 + z) ^ Double.doubleToLongBits(y));
        for (int i = 0; i < 70; i++) {
            float up = rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            chips.add(new Chip(Curves.cos(angle) * flat, up, Curves.sin(angle) * flat, rng.range(0.35f, 1.2f), rng.unit()));
        }
        int count = ground.near() && !ghost ? Math.round(Curves.clamp(36 + radius * 2f, 36, 150)) : 0;
        for (int i = 0; i < count; i++) {
            dusts.add(new Dust((i / (float) count * 2f + rng.signed() * 0.01f) * 6.2832f, rng.unit() < 0.7f ? rng.range(0.84f, 1f) : rng.range(0.45f, 0.84f),
                    rng.range(0.7f, 1.3f), rng.below(32), rng.range(0.6f, 1f)));
        }
    }

    /**
     * @param radius le rayon atteint par la sphere, en blocs
     * @param rise   le temps pour l'atteindre, en secondes
     * @param fall   le temps de l'effondrement, en secondes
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
        orb.glare(orb.ghost ? 0.10f : 0.20f);
    }

    private void glare(float strength) {
        int rgb = Math.round(Curves.mix(fire.red, 1f, 0.6f) * 255f) << 16 | Math.round(Curves.mix(fire.green, 1f, 0.6f) * 255f) << 8
                | Math.round(Curves.mix(fire.blue, 1f, 0.6f) * 255f);
        Glare.from(x, y, z, Curves.unit(strength + radius * 0.008f), 40f + radius * 6f, 0.5f, rgb);
    }

    @Override
    public void tick() {
        super.tick();
        float t = age / 20f;
        if (driver != null && rise == Float.MAX_VALUE) {
            before = now;
            float wanted = driver.radius();
            if (wanted < 0f) {
                rise = t;
            } else {
                now = Math.min(wanted, radius);
            }
        }
        if (!burst && t >= rise + fall) {
            burst = true;
            if (!ghost && t < rise + fall + 1f) {
                Shake.from(x, y, z, Curves.unit(0.35f + radius * 0.012f), 30f + radius * 6f, 0.5f + radius * 0.02f);
                glare(0.25f);
            }
        }
    }

    @Override
    public boolean done() {
        return age / 20f > rise + fall + (ghost ? 0f : tail);
    }

    @Override
    public void draw(Frame frame, float t) {
        float end = rise + fall;
        // le soleil ne compte pas : une sphere n'est faite que de sa propre lumiere
        Brush brush = frame.brush(x, y, z, Curves.clamp(radius / 26f, 0.0625f, 2f), fire, 1f, 0f);
        float beat = Frame.beat(t);
        if (t < end) {
            float closing = t < rise ? 0f : (t - rise) / fall;
            float grown = driver != null ? Curves.mix(before, now, Curves.unit(t * 20f - age)) / radius
                    : t < rise ? 1f - (float) Math.pow(1f - t / rise, 1.7) : 1f;
            if (ghost && closing > 0.75f) {
                return;
            }
            float size = radius * grown * (ghost ? 1f + 0.1f * closing : 1f - closing * closing * closing);
            frame.light(x, y, z, size * 3f + 10f, fire, ghost ? 1f : 2f);
            if (size > 0.05f && !frame.behind(x, y, z, size)) {
                brush.orb(size, beat * 0.35f, beat * 9f, ghost, rainbow ? hue(beat * 2.4f) : 0);
                if (!ghost) {
                    drawPull(brush, t, size, grown);
                }
            }
            return;
        }
        if (ghost) {
            return;
        }
        float since = t - end;
        frame.light(x, y, z, 12f + radius * 4f, fire, 3f * Curves.pulse(since, 0.02f, 0.25f + radius * 0.006f));
        if (frame.behind(x, y, z, radius * 4f)) {
            return;
        }
        if (since < 0.12f) {
            brush.star(0f, 0f, 0f, radius * (since < 0.06f ? 0.9f : 1.3f), 0.30f, 12, Math.round(radius));
        }
        drawChips(brush, since);
        drawDust(brush, since, Frame.beat(since));
    }

    /** Une teinte qui tourne, pour la sphere arc-en-ciel. */
    private static int hue(float turn) {
        return Brush.pack(0.55f + 0.45f * Curves.sin(turn), 0.55f + 0.45f * Curves.sin(turn + 2.094f), 0.55f + 0.45f * Curves.sin(turn + 4.189f), 1f);
    }

    /** L'air est aspire : des pixels filent vers le centre. */
    private void drawPull(Brush brush, float t, float size, float grown) {
        for (Chip chip : chips) {
            float way = chip.phase + t * (0.6f + chip.speed);
            way -= (float) Math.floor(way);
            float far = size + radius * 1.1f * (1f - way) * (1f - way);
            if (chip.phase < grown) {
                brush.ember(chip.dx * far, chip.dy * far, chip.dz * far, way > 0.6f ? 2 : 1, 0.45f + 0.5f * way);
            }
        }
    }

    private void drawChips(Brush brush, float since) {
        for (Chip chip : chips) {
            float end = tail * (0.25f + 0.5f * chip.phase);
            if (since > end) {
                continue;
            }
            float went = (10f + radius * 2.8f) * chip.speed * Curves.drag(since, 1.9f) / 1.9f;
            float py = chip.dy * went - 2.2f * since * since;
            if (ground.near() && py + y < ground.floor) {
                continue;
            }
            float left = 1f - since / end;
            brush.ember(chip.dx * went, py, chip.dz * went, left > 0.5f ? 2 : 1, 0.25f + 0.7f * left);
        }
    }

    private void drawDust(Brush brush, float since, float beat) {
        for (Dust dust : dusts) {
            float end = tail * dust.end;
            float old = beat / end;
            float out = radius * (0.5f + 2.2f * dust.out * Curves.drag(since, 1.9f));
            float size = (0.6f + radius * 0.15f * (0.5f + 0.5f * Curves.drag(since, 2f))) * dust.size;
            float cos = Curves.cos(dust.angle);
            float sin = Curves.sin(dust.angle);
            float py = ground.height(dust.angle, out) - (float) y + size * 0.5f;
            brush.dust(cos * out, py, sin * out, size, dust.drawing, old < 0.3f ? 0f : (old - 0.3f) / 0.7f, 0f, ground, cos, 0.3f, sin, 0.16f);
        }
    }
}
