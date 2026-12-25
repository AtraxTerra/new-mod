package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.client.Glare;
import fr.atraxterra.ondedechoc.client.Shake;
import fr.atraxterra.ondedechoc.compat.Flywheel;
import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.engine.Effect;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Frame;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.engine.Rng;
import fr.atraxterra.ondedechoc.render.Film;
import fr.atraxterra.ondedechoc.render.Fire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Le champignon d'une bombe nucleaire. Le nuage lui-meme est filme : une bulle de gaz brulant
 * simulee au ras d'un sol poussiereux, qui monte, s'enroule, s'etale et se disperse. On y ajoute
 * ce qui depend du lieu : l'eclair, la poussiere que l'onde souleve en suivant le relief, la cendre.
 *
 * <p>Tout est calcule d'apres l'age : un joueur qui arrive au milieu voit le champignon tel
 * qu'il est a cet instant, sans rejouer ce qui precede.
 */
public final class Mushroom extends Effect {

    /** L'onde de choc avance de tant de blocs par seconde. */
    public static final float FRONT = 75f;

    /** Une bouffee de poussiere : son angle, sa distance, sa taille, son rythme, son image. */
    private record Dust(float angle, float out, float size, float speed, boolean flip) {
    }

    private final float scale;
    /** L'unite de longueur : 1 pour une bombe de rayon 100. */
    private final float unit;
    /** L'unite de temps. */
    private final float pace;
    private float life;
    private final Fire fire;
    private final Ground ground;
    private final float base;
    private final float reach;
    private final float windX;
    private final float windZ;
    private final boolean flip;
    private final float[] soil;
    /** La couleur du nuage : rousse au depart, puis celle de la vapeur. */
    private final float[] young;
    private final float[] old;
    private final Dust[] surge;
    private final Dust[] ring;
    private final float[] ash;

    private @Nullable Entity anchor;
    private @Nullable CompletableFuture<Ground.Relief> relief;
    /** Le fond du cratere, puis le pied de la tige qui le rejoint. */
    private float deep;
    private float pit;
    private float pitBefore;
    private boolean struck;
    private boolean flashed;
    /** La force du souffle sur le joueur, pour les champignons de Leafia ; 0 : aucune. */
    private float push;
    private @Nullable Arrival arrival;

    private Mushroom(ClientLevel level, double x, double y, double z, float scale, Fire fire, int startAge) {
        super(level, x, y, z);
        this.age = startAge;
        this.scale = scale;
        this.unit = (float) Math.pow(scale, 0.8);
        this.pace = (float) Math.pow(scale, 0.35);
        this.life = (15f + 60f * (float) Math.pow(scale, 0.4)) * Settings.share(Settings.LINGER);
        this.fire = fire;
        this.reach = 16f + 304f * unit;
        this.ground = new Ground(level, x, y, z, 12f + 30f * unit, reach, 72, 28);
        if (ground.partial() && ModList.get().isLoaded("crankshaft")) {
            this.relief = Flywheel.relief(x, z, reach);
        }
        this.base = ground.near() ? ground.floor - (float) y : 0f;
        this.deep = base;
        this.pit = base;
        this.pitBefore = base;
        this.soil = ground.water ? new float[]{0.70f, 0.76f, 0.80f} : new float[]{ground.r, ground.g, ground.b};
        this.young = switch (fire) {
            case BALE -> new float[]{0.46f, 0.54f, 0.40f};
            case DIGAMMA -> new float[]{0.30f, 0.17f, 0.16f};
            case COLD -> new float[]{0.72f, 0.80f, 0.88f};
            case AMAT -> new float[]{0.58f, 0.48f, 0.60f};
            default -> new float[]{0.60f, 0.49f, 0.42f};
        };
        this.old = switch (fire) {
            case BALE -> new float[]{0.60f, 0.66f, 0.56f};
            case DIGAMMA -> new float[]{0.36f, 0.30f, 0.30f};
            case COLD -> new float[]{0.88f, 0.93f, 0.98f};
            default -> new float[]{0.73f, 0.70f, 0.675f};
        };

        Rng rng = new Rng(Double.doubleToLongBits(x * 17 + z) ^ Double.doubleToLongBits(y));
        this.flip = rng.unit() < 0.5f;
        float to = (level.getGameTime() / 24000f + 0.7f) * 6.28f;
        float wind = rng.range(0.4f, 0.9f);
        this.windX = Curves.cos(to) * wind;
        this.windZ = Curves.sin(to) * wind;
        surge = new Dust[ground.near() ? 34 : 0];
        for (int i = 0; i < surge.length; i++) {
            float far = rng.unit();
            surge[i] = new Dust((i / (float) surge.length * 3f + rng.signed() * 0.05f) * 6.2832f, 0.25f + 0.75f * far,
                    rng.range(0.45f, 0.75f) * (1.5f - 0.8f * far), rng.range(0.70f, 1.2f), rng.unit() < 0.5f);
        }
        ring = new Dust[ground.near() ? 56 : 0];
        for (int i = 0; i < ring.length; i++) {
            ring[i] = new Dust((i + rng.signed() * 0.4f) / ring.length * 6.2832f, rng.unit(), rng.range(0.7f, 1.4f), rng.range(0.8f, 1.2f), rng.unit() < 0.5f);
        }
        ash = new float[scale < 0.2f ? 0 : 220 * 5];
        for (int i = 0; i < ash.length; i++) {
            ash[i] = rng.unit();
        }
    }

    /**
     * @param scale    1 pour une bombe de rayon 100 ; 0,1 pour une ogive de poche
     * @param startAge l'age du champignon, en vingtiemes de seconde, s'il est pris en route
     */
    public static Mushroom start(ClientLevel level, double x, double y, double z, float scale, Fire fire, int startAge) {
        Mushroom mushroom = new Mushroom(level, x, y, z, Curves.clamp(scale, 0.06f, 8f), fire, startAge);
        Engine.add(mushroom);
        return mushroom;
    }

    /** Tant que l'entite d'origine est la, le nuage ne commence pas a se dissiper. */
    public Mushroom anchoredTo(Entity entity) {
        anchor = entity;
        return this;
    }

    public boolean follows(Entity entity) {
        return anchor == entity;
    }

    /** Le champignon deja en cours a cet endroit, si le joueur ne fait que revenir a portee. */
    public static @Nullable Mushroom at(ClientLevel level, double x, double y, double z) {
        return Engine.find(Mushroom.class, level, x, y, z, 3.0);
    }

    /** Ce qui se joue quand l'onde atteint le joueur : le son de NTM, ou celui de Leafia. */
    @FunctionalInterface
    public interface Arrival {
        void at(ClientLevel level, double x, double y, double z, float dist);
    }

    public Mushroom arriving(@Nullable Arrival what) {
        arrival = what;
        return this;
    }

    /** Leafia repousse le joueur quand l'onde passe ; on garde son calcul, a l'instant ou la notre arrive. */
    public Mushroom pushing(float amplitude) {
        push = amplitude;
        return this;
    }

    private void shove(Player player) {
        Vec3 way = player.getEyePosition().subtract(x, y, z);
        double length = way.length();
        if (length > 0.0) {
            float force = (float) Math.pow(Math.pow(Math.max(push - length * 0.5, 0.0) / push, 2.0) * push, 0.9) / 4.0f;
            player.setDeltaMovement(player.getDeltaMovement().add(way.scale(force / length)));
        }
    }

    /** Recale l'horloge si le serveur a pris de l'avance ou du retard. */
    public void sync(int serverAge) {
        if (Math.abs(serverAge - age) > 30) {
            age = serverAge;
        }
    }

    @Override
    public void tick() {
        super.tick();
        float t = age / 20f;
        if (!flashed) {
            flashed = true;
            if (t < 2f) {
                Glare.from(x, y + 14 * unit, z, Curves.unit(0.45f + 0.5f * unit), 260f + 900f * unit, 0.8f + 1.4f * pace, 0xFFFFFF);
            }
        }
        if (t < 3f * pace && scale >= 0.2f) {
            level.setSkyFlashTime(2);
        }
        if (!struck && Minecraft.getInstance().player != null) {
            strike(Minecraft.getInstance().player, t);
        }
        if (anchor != null) {
            if (anchor.isRemoved()) {
                anchor = null;
            } else {
                life = Math.max(life, (t + 1f) / 0.5f);
            }
        }
        if (relief != null && relief.isDone()) {
            if (!relief.isCompletedExceptionally() && relief.getNow(null) != null) {
                ground.survey(level, relief.getNow(null));
            }
            relief = null;
        }
        pitBefore = pit;
        if (age % 10 == 0) {
            deep = Curves.clamp(bottom() - (float) y, base - 45f * unit, base);
        }
        // le cratere apparait d'un coup ; la tige, elle, y descend en douceur
        pit += (deep - pit) * 0.10f;
    }

    /** L'onde rejoint le joueur : le sol tremble d'abord, puis le souffle et le bruit arrivent. */
    private void strike(Player player, float t) {
        float dist = (float) Math.sqrt(player.distanceToSqr(x, y, z));
        float quake = 1f - dist / (120f + 520f * unit);
        if (quake > 0f && t > dist / (FRONT * 4f)) {
            Shake.add(0.30f * quake, 0.4f);
        }
        if (t < dist / FRONT) {
            return;
        }
        struck = true;
        if (t < dist / FRONT + 3f) {
            float blow = 1f - dist / (160f + 800f * unit);
            Shake.add(Curves.unit(0.25f + 0.95f * blow) * Curves.unit(0.4f + unit), 1.2f + 2.2f * pace * Math.max(blow, 0f));
            if (arrival != null) {
                arrival.at(level, x, y, z, dist);
            }
            if (push > 0f) {
                shove(player);
            }
        }
    }

    /**
     * Ou pose le pied de la tige, a mesure que le cratere se creuse. On regarde aussi autour du
     * centre : dans un cratere que la mer remplit, il reste un puits a sec sous la surface.
     */
    private float bottom() {
        int step = Math.max(2, Math.round(9f * unit));
        float top = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 5; i++) {
            int bx = (int) Math.floor(x) + (i == 1 ? step : i == 2 ? -step : 0);
            int bz = (int) Math.floor(z) + (i == 3 ? step : i == 4 ? -step : 0);
            if (Ground.loaded(level, bx, bz)) {
                top = Math.max(top, level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz));
            }
        }
        return top == Float.NEGATIVE_INFINITY ? (float) y + pit : top;
    }

    @Override
    public boolean done() {
        return age / 20f > life;
    }

    /** L'instant du film : le nuage monte a son allure, puis s'etale de plus en plus lentement jusqu'a la fin. */
    private float film(float t) {
        float s = Math.max(0f, t / pace - 0.35f) * 0.50f;
        float slow = 8.5f;
        float end = Film.MUSHROOM.length();
        float rest = Math.max(life / pace * 0.50f - slow, 1f);
        return s < slow ? s : slow + (end - slow) * Curves.drag((s - slow) / rest, 1.4f) / Curves.drag(1f, 1.4f);
    }

    @Override
    public void draw(Frame frame, float t) {
        float ox = (float) (x - frame.camX);
        float oy = (float) (y - frame.camY);
        float oz = (float) (z - frame.camZ);
        float s = film(t);
        float ball = 23f * unit;
        // ou est le coeur du nuage, pour sa lumiere
        float high = base + ball * (1.05f + 4.9f * Curves.drag(s, 0.22f));
        float driftX = windX * t * 0.5f;
        float driftZ = windZ * t * 0.5f;

        lights(frame, t, s, ox, oy, oz, high, driftX, driftZ, ball);
        float front = 6f * unit + FRONT * t;
        float end = 420f * unit + 120f;
        if (front < end) {
            float left = 1f - front / end;
            frame.shock(x, y + base, z, front, 3f + 6f * unit, 0.030f * (float) Math.pow(left, 1.6));
        }
        drawAsh(frame, t);
        if (frame.behind(ox, oy + ball * 4f, oz, ball * 8f + reach)) {
            return;
        }
        float ending = 1f - Curves.smooth(life * 0.62f, life, t);
        // la boule de feu enfle avant que le film ne commence
        float grown = 1f - 0.86f * (float) Math.exp(-t / (0.13f * pace));
        float foot = ground.near() ? Curves.mix(pitBefore, pit, Curves.unit(t * 20f - age)) : 0f;
        float aged = Curves.smooth(2.2f, 8f, s);
        float[] smoke = {Curves.mix(young[0], old[0], aged), Curves.mix(young[1], old[1], aged), Curves.mix(young[2], old[2], aged)};
        frame.reels.add(Film.MUSHROOM, ox, oy + foot, oz, ball * grown, s, flip, driftX, driftZ, smoke, soil, ending, 1.1f, fire, 1f, 0f);
        drawSurge(frame, t, ox, oy, oz, ending);
        drawRing(frame, t, ox, oy, oz);
    }

    private void lights(Frame frame, float t, float s, float ox, float oy, float oz, float high, float driftX, float driftZ, float ball) {
        float[] c = Tones.of(fire);
        float flash = Curves.pulse(t, 0.05f, 0.55f * pace);
        float ember = Curves.pulse(t, 0.4f * pace, 4.6f * pace);
        float white = Curves.unit(flash * 1.2f);
        float[] tone = {Curves.mix(c[0], 1f, white), Curves.mix(c[1], 1f, white), Curves.mix(c[2], 1f, white)};
        frame.light(x + driftX, y + high, z + driftZ, ball * 1.7f, tone, flash * 45f + ember * 24f);
        if (flash > 0.004f) {
            // l'eblouissement de l'objectif : il ne dure que le temps de l'eclair
            frame.glows.glow(ox, oy + high, oz, ball * (3.6f + 2.2f * Curves.drag(t, 1.4f / pace)), Tones.pale(c, 0.75f), flash * 4f);
        }
        if (ember > 0.02f) {
            frame.glows.glow(ox + driftX, oy + high, oz + driftZ, ball * 3.4f, c, 0.16f * ember);
        }
    }

    /** La poussiere du cratere, qui deborde et court au ras du sol. */
    private void drawSurge(Frame frame, float t, float ox, float oy, float oz, float ending) {
        for (Dust dust : surge) {
            float s = t / pace * 0.16f * dust.speed;
            if (s > Film.DUST.length()) {
                continue;
            }
            float out = unit * (14f + 100f * dust.out * Curves.drag(t - 0.1f * pace, 0.20f / pace));
            float py = ground.height(dust.angle, out) - (float) y;
            frame.reels.add(Film.DUST, ox + Curves.cos(dust.angle) * out, oy + py, oz + Curves.sin(dust.angle) * out, 13f * unit * dust.size, 0.3f + s, dust.flip,
                    windX * t * 0.2f, windZ * t * 0.2f, soil, soil, 0.55f * ground.cover(dust.angle, out) * Curves.smooth(0.1f, 0.7f * pace, t) * (1f - Curves.smooth(1.5f, 3.2f, s)) * ending, 0f, fire, 1f, 0f);
        }
    }

    /** La poussiere que le front de l'onde souleve en passant : dense au depart, elle s'efface avant que ses bouffees ne se separent. */
    private void drawRing(Frame frame, float t, float ox, float oy, float oz) {
        float front = 6f * unit + FRONT * t;
        float old = front / (12f + 135f * unit);
        if (old >= 1f) {
            return;
        }
        for (Dust dust : ring) {
            float out = front - (3f + 14f * dust.out) * (0.4f + 0.6f * unit);
            if (out < 3f) {
                continue;
            }
            float py = ground.height(dust.angle, out) - (float) y;
            frame.reels.add(Film.DUST, ox + Curves.cos(dust.angle) * out, oy + py, oz + Curves.sin(dust.angle) * out, (1.8f + 3.6f * old) * dust.size * Curves.clamp(unit, 0.35f, 1.6f),
                    0.30f + 1.6f * old * dust.speed, dust.flip, 0f, 0f, soil, soil, 0.50f * ground.cover(dust.angle, out) * (1f - old) * (1f - old), 0f, fire, 1f, 0f);
        }
    }

    /** La cendre et les braises qui retombent autour du joueur, s'il est pres du cratere. */
    private void drawAsh(Frame frame, float t) {
        float start = 7f * pace;
        double dx = x - frame.camX;
        double dz = z - frame.camZ;
        float near = Curves.unit(1.35f - (float) Math.sqrt(dx * dx + dz * dz) / (190f * unit));
        if (ash.length == 0 || t < start || near <= 0f) {
            return;
        }
        float show = Curves.smooth(start, start + 6f, t) * near * (1f - Curves.smooth(life * 0.6f, life, t));
        float box = 26f;
        for (int i = 0; i < ash.length; i += 5) {
            float px = wrap((float) (ash[i] * box + windX * t * 2f + Curves.sin(t * 0.8f + ash[i + 4] * 30f) * 0.5f - frame.camX % box), box);
            float py = wrap((float) (ash[i + 1] * box - (1.2f + 0.8f * ash[i + 3]) * t - frame.camY % box), box);
            float pz = wrap((float) (ash[i + 2] * box + windZ * t * 2f + Curves.cos(t * 0.7f + ash[i + 4] * 20f) * 0.5f - frame.camZ % box), box);
            float dist = (float) Math.sqrt(px * px + py * py + pz * pz);
            float fade = show * Curves.unit((box * 0.5f - dist) * 0.25f) * Curves.unit(dist - 0.4f);
            if (fade <= 0.01f) {
                continue;
            }
            boolean live = ash[i + 4] > 0.86f && t < start + 26f * pace;
            float gray = 0.16f + 0.26f * ash[i + 3];
            frame.sparks.flake(px, py, pz, 0.012f + 0.018f * ash[i + 3], gray, live ? 0.42f + 0.30f * Curves.sin(t * 7f + ash[i + 4] * 90f) : 0f, fade * 0.85f, fire);
        }
    }

    private static float wrap(float v, float box) {
        float w = v % box;
        if (w < 0f) {
            w += box;
        }
        return w - box * 0.5f;
    }
}
