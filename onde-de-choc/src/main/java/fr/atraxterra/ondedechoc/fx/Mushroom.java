package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.client.Glare;
import fr.atraxterra.ondedechoc.client.Shake;
import fr.atraxterra.ondedechoc.client.Sounds;
import fr.atraxterra.ondedechoc.compat.Flywheel;
import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.engine.Effect;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Frame;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.engine.Puffs;
import fr.atraxterra.ondedechoc.engine.Rng;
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
 * Le champignon d'une bombe nucleaire. L'eclair, la boule de feu qui monte et s'enroule en
 * anneau, la tige de poussiere aspiree derriere elle, l'onde qui souleve le sol en passant,
 * les couronnes de vapeur, puis la cendre qui retombe.
 *
 * <p>Tout est calcule d'apres l'age : un joueur qui arrive au milieu voit le champignon tel
 * qu'il est a cet instant, sans rejouer ce qui precede.
 */
public final class Mushroom extends Effect {

    /** L'onde de choc avance de tant de blocs par seconde. */
    public static final float FRONT = 75f;

    private static final int CAP = 7;
    private static final int DOME = 5;
    private static final int STEM = 6;
    private static final int SURGE = 6;
    private static final int RING = 6;
    private static final int VAPOR = 6;
    private static final int ASH = 5;

    private final float scale;
    /** L'unite de longueur : 1 pour une bombe de rayon 100. */
    private final float unit;
    /** L'unite de temps. */
    private final float pace;
    private float life;
    private @Nullable Entity anchor;
    private final Fire fire;
    private final Ground ground;
    private final float base;
    private final float humid;
    private final float[] cap;
    private final float[] dome;
    private final float[] stem;
    private final float[] surge;
    private final float[] ring;
    private final float[] vapor;
    private final float[] ash;
    private final float reach;
    private final float windX;
    private final float windZ;
    private final float smokeR;
    private final float smokeG;
    private final float smokeB;
    private @Nullable CompletableFuture<Ground.Relief> relief;
    /** Le fond du cratere, puis le pied de la tige qui le rejoint. */
    private float deep;
    private float pit;
    private float pitBefore;
    private boolean struck;
    private boolean loud = true;
    /** La force du souffle sur le joueur, pour les champignons de Leafia ; 0 : aucune. */
    private float push;
    private @Nullable Arrival arrival;
    private boolean flashed;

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
        float rain = level.getBiome(net.minecraft.core.BlockPos.containing(x, y, z)).value().getModifiedClimateSettings().downfall();
        this.humid = Curves.unit(rain * 1.3f);

        Rng rng = new Rng(Double.doubleToLongBits(x * 17 + z) ^ Double.doubleToLongBits(y));
        float to = (level.getGameTime() / 24000f + 0.7f) * 6.28f;
        float wind = rng.range(0.7f, 1.5f);
        this.windX = Curves.cos(to) * wind;
        this.windZ = Curves.sin(to) * wind;
        // la fumee prend un peu de la couleur du sol arrache
        float gray = fire == Fire.COLD ? 0.80f : fire == Fire.DIGAMMA ? 0.20f : 0.64f;
        float dirt = fire == Fire.PLAIN ? 0.36f : 0.16f;
        this.smokeR = Curves.mix(gray, ground.r * 0.80f, dirt);
        this.smokeG = Curves.mix(gray * (fire == Fire.BALE ? 1.10f : 0.98f), ground.g * 0.80f, dirt);
        this.smokeB = Curves.mix(gray * (fire == Fire.COLD ? 1.12f : 0.95f), ground.b * 0.80f, dirt);

        float many = Settings.quality().detail * Curves.clamp(0.35f + scale * 1.1f, 0.35f, 1.15f);
        cap = new float[Math.round(1250 * many) * CAP];
        for (int i = 0; i < cap.length; i += CAP) {
            boolean inside = rng.unit() < 0.24f;
            cap[i] = rng.angle();
            cap[i + 1] = rng.angle();
            cap[i + 2] = inside ? rng.range(0.15f, 0.62f) : rng.range(0.72f, 1.04f);
            cap[i + 3] = (inside ? 1.5f : 1f) * rng.range(0.62f, 1.30f);
            cap[i + 4] = rng.unit();
            cap[i + 5] = rng.unit();
            cap[i + 6] = rng.signed();
        }
        dome = new float[Math.round(330 * many) * DOME];
        for (int i = 0; i < dome.length; i += DOME) {
            dome[i] = rng.angle();
            dome[i + 1] = rng.unit();
            dome[i + 2] = rng.range(0.8f, 1.25f);
            dome[i + 3] = rng.unit();
            dome[i + 4] = rng.unit();
        }
        stem = new float[Math.round(560 * many) * STEM];
        for (int i = 0; i < stem.length; i += STEM) {
            stem[i] = rng.angle();
            stem[i + 1] = rng.unit();
            stem[i + 2] = rng.range(0.35f, 1f);
            stem[i + 3] = rng.range(0.75f, 1.3f);
            stem[i + 4] = rng.unit();
            stem[i + 5] = rng.range(0.75f, 1.25f);
        }
        surge = new float[Math.round(380 * many) * SURGE];
        for (int i = 0; i < surge.length; i += SURGE) {
            surge[i] = rng.angle();
            surge[i + 1] = (float) Math.sqrt(rng.unit());
            surge[i + 2] = rng.range(0.75f, 1.35f);
            surge[i + 3] = rng.unit();
            surge[i + 4] = rng.unit();
            surge[i + 5] = rng.range(0.6f, 1f);
        }
        ring = new float[Math.round(460 * many) * RING];
        for (int i = 0; i < ring.length; i += RING) {
            // reparties tout autour : le front doit se lire comme un mur, sans trou
            ring[i] = (i / (float) ring.length + rng.signed() * 0.004f) * 6.2832f * 7f;
            ring[i + 1] = (float) Math.sqrt(rng.range(0.02f, 1f));
            ring[i + 2] = rng.range(0.7f, 1.4f);
            ring[i + 3] = rng.unit();
            ring[i + 4] = rng.range(0.7f, 1.2f);
            ring[i + 5] = rng.unit();
        }
        vapor = new float[humid < 0.15f || scale < 0.2f ? 0 : Math.round(270 * many) * VAPOR];
        for (int i = 0; i < vapor.length; i += VAPOR) {
            vapor[i] = rng.angle();
            vapor[i + 1] = rng.below(3);
            vapor[i + 2] = rng.bell();
            vapor[i + 3] = rng.range(0.7f, 1.3f);
            vapor[i + 4] = rng.unit();
            vapor[i + 5] = rng.unit();
        }
        ash = new float[scale < 0.2f ? 0 : Math.round(260 * Settings.quality().detail) * ASH];
        for (int i = 0; i < ash.length; i += ASH) {
            ash[i] = rng.unit();
            ash[i + 1] = rng.unit();
            ash[i + 2] = rng.unit();
            ash[i + 3] = rng.range(0.5f, 1.3f);
            ash[i + 4] = rng.unit();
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

    /** Sans le son de l'onde : le champignon d'origine etait muet, ou un autre s'en charge. */
    public Mushroom quiet() {
        loud = false;
        return this;
    }

    /** Ce qui se joue quand l'onde atteint le joueur, en plus des sons de l'addon. */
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

    private void shove(Player player, float dist) {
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
                float far = 260f + 900f * unit;
                Glare.from(x, y + 14 * unit, z, Curves.unit(0.55f + 0.6f * unit), far, 1.2f + 2.6f * pace, 0xFFFFFF);
            }
        }
        if (t < 5f * pace && scale >= 0.2f) {
            level.setSkyFlashTime(2);
        }
        Minecraft game = Minecraft.getInstance();
        if (!struck && game.player != null) {
            float dist = (float) Math.sqrt(game.player.distanceToSqr(x, y, z));
            // le sol tremble avant que l'air n'arrive
            float quake = 1f - dist / (120f + 520f * unit);
            if (quake > 0f && t > dist / (FRONT * 4f)) {
                Shake.add(0.30f * quake, 0.4f);
            }
            if (t >= dist / FRONT) {
                struck = true;
                if (t < dist / FRONT + 3f) {
                    float blow = 1f - dist / (160f + 800f * unit);
                    Shake.add(Curves.unit(0.25f + 0.95f * blow) * Curves.unit(0.4f + unit), 1.2f + 2.2f * pace * Math.max(blow, 0f));
                    if (loud) {
                        Sounds.nuke(x, y, z, unit, Curves.unit(blow));
                    }
                    if (arrival != null) {
                        arrival.at(level, x, y, z, dist);
                    }
                    if (push > 0f) {
                        shove(game.player, dist);
                    }
                }
            }
        }
        if (anchor != null) {
            if (anchor.isRemoved()) {
                anchor = null;
            } else {
                life = Math.max(life, (t + 1f) / 0.55f);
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

    @Override
    public void draw(Frame frame, float t) {
        float ox = (float) (x - frame.camX);
        float oy = (float) (y - frame.camY);
        float oz = (float) (z - frame.camZ);
        float ending = 1f - Curves.smooth(life * 0.55f, life, t);
        // le coeur : sa hauteur, le rayon de l'anneau et son epaisseur
        float high = base + unit * (9f + 141f * Curves.drag(t - 0.25f * pace, 0.115f / pace) + 0.18f * t);
        float wide = unit * (4f + 50f * Curves.drag(t - 0.5f * pace, 0.105f / pace) + 0.22f * t);
        float thick = unit * (24f * Curves.drag(t, 3.2f / pace) + 10f * Curves.drag(t, 0.10f / pace) + 0.05f * t);
        float driftX = windX * t * 0.55f;
        float driftZ = windZ * t * 0.55f;
        float cx = ox + driftX;
        float cz = oz + driftZ;
        float shine = Curves.pulse(t, 0.05f, 3.4f * pace);
        float[] c = Tones.of(fire);

        lights(frame, t, high, driftX, driftZ, thick, c);
        shocks(frame, t);
        drawAsh(frame, t, ox, oy, oz, ending);
        if (frame.behind(ox, oy + high * 0.5f, oz, high + wide + thick * 2f + reach)) {
            return;
        }
        drawCap(frame, t, cx, oy + high, cz, wide, thick, ending, shine, c);
        drawDome(frame, t, cx, oy + high, cz, wide, thick, ending, shine, c);
        drawStem(frame, t, ox, oy, oz, high, wide, thick, driftX, driftZ, ending, shine, c);
        drawSurge(frame, t, ox, oy, oz, ending, shine, c);
        drawRing(frame, t, ox, oy, oz);
        drawVapor(frame, t, cx, oy, cz, high, wide, thick);
    }

    private void lights(Frame frame, float t, float high, float driftX, float driftZ, float thick, float[] c) {
        float flash = Curves.pulse(t, 0.05f, 0.55f * pace);
        float ember = Curves.pulse(t, 0.4f * pace, 4.2f * pace);
        float white = Curves.unit(flash * 1.2f);
        float light = flash * 9f + ember * 4.6f;
        frame.light(x + driftX, y + high, z + driftZ, 110f + 330f * unit,
                Curves.mix(c[0], 1f, white) * light, Curves.mix(c[1], 1f, white) * light, Curves.mix(c[2], 1f, white) * light);

        float ox = (float) (x + driftX - frame.camX);
        float oy = (float) (y + high - frame.camY);
        float oz = (float) (z + driftZ - frame.camZ);
        int row = Puffs.pack(0, 0, 0, fire.row());
        int kind = Puffs.pack(1f, 1f, 0f, Puffs.GLOW / 255f);
        if (flash > 0.004f) {
            float size = unit * (95f + 60f * Curves.drag(t, 1.4f / pace));
            frame.puffs.add(ox, oy, oz, size, 0f, 0f, 0f, flash * 5f, Puffs.pack(1f, Curves.mix(c[1], 1f, 0.8f), Curves.mix(c[2], 1f, 0.7f), 1f), 0, row, kind);
        }
        if (ember > 0.01f) {
            frame.puffs.add(ox, oy, oz, thick * 4.6f, 0f, 0f, 0f, 0.42f * ember, Puffs.pack(c[0], c[1], c[2], 1f), 0, row, kind);
        }
    }

    private void shocks(Frame frame, float t) {
        float front = 6f * unit + FRONT * t;
        float end = 420f * unit + 120f;
        if (front < end) {
            float left = 1f - front / end;
            float dew = humid * 0.55f * Curves.smooth(0.25f * pace, 0.7f * pace, t) * (1f - Curves.smooth(1.2f * pace, 2.8f * pace, t));
            frame.shock(x, y + base, z, front, 3f + 7f * unit, 0.055f * (float) Math.pow(left, 1.4), dew);
        }
    }

    private void drawCap(Frame frame, float t, float cx, float cy, float cz, float wide, float thick, float ending, float shine, float[] c) {
        float roll = 7.2f * Curves.drag(t, 0.075f / pace);
        float age = Curves.unit(t / life);
        float crisp = Curves.mix(0.95f, 0.55f, Curves.smooth(3f * pace, 26f * pace, t));
        float pale = Curves.smooth(5f * pace, 24f * pace, t);
        float grow = Curves.unit(t / 0.12f);
        for (int i = 0; i < cap.length; i += CAP) {
            float depth = cap[i + 2];
            // l'anneau tourne sur lui-meme : le centre monte, le bord redescend
            float turn = cap[i + 1] - roll * (1.25f - 0.45f * depth) * (0.85f + 0.3f * cap[i + 5]);
            float along = cap[i] + cap[i + 6] * 0.12f * Curves.sin(t * 0.12f + cap[i + 4] * 6f);
            float bulge = 1f + 0.10f * Curves.sin(along * 3f + 1.3f) + 0.10f * Curves.sin(along * 7f + turn * 2f + 0.4f) + 0.07f * Curves.sin(along * 13f - turn * 3f);
            float cosT = Curves.cos(turn);
            float sinT = Curves.sin(turn);
            float out = wide + thick * depth * cosT * bulge;
            float up = thick * depth * sinT * (sinT > 0f ? 0.92f : 0.66f) * bulge;
            float cosA = Curves.cos(along);
            float sinA = Curves.sin(along);
            float px = cosA * out;
            float pz = sinA * out;
            float size = thick * (0.245f + 0.05f * age) * cap[i + 3] * grow;
            float cool = t / (pace * (7.6f + 12f * (1f - depth) + 9.5f * cap[i + 5]));
            float heat = Curves.unit(1.10f - cool);
            heat = heat * heat * (1.5f - 0.5f * heat);
            // le dessous reste rouge : c'est la que l'air chaud entre
            heat = Math.max(heat, 0.64f * Curves.unit(-sinT * 0.8f + 0.35f) * Curves.unit(1.25f - t / (19f * pace)) * (0.55f + 0.45f * cap[i + 5]));
            float wear = 0.03f + 0.80f * Curves.unit((age - 0.30f - 0.28f * cap[i + 4]) / 0.62f);
            // les creux entre les lobes sont plus sombres que les bosses
            float tone = Curves.mix(0.60f, 1.10f, pale) * (0.90f + 0.20f * cap[i + 5]) * Curves.clamp(1f + (bulge - 1f) * 1.2f, 0.74f, 1.22f);
            float lit = shine * 0.55f * (1f - depth * 0.4f);
            frame.puffs.add(cx + px, cy + up, cz + pz, size, cap[i + 4] * 6.28f + cap[i + 6] * t * 0.03f, cap[i + 4], wear, heat,
                    Puffs.pack(smokeR * tone, smokeG * tone, smokeB * tone, ending * 0.97f),
                    Puffs.packSigned(cosA * cosT, sinT, sinA * cosT, 0.66f),
                    Puffs.pack(c[0] * lit, c[1] * lit, c[2] * lit, fire.row()),
                    Puffs.pack(1f, 0f, crisp, 0f));
        }
    }

    /** Le dessus du chapeau, la ou l'anneau laisserait un trou. */
    private void drawDome(Frame frame, float t, float cx, float cy, float cz, float wide, float thick, float ending, float shine, float[] c) {
        float age = Curves.unit(t / life);
        float pale = Curves.smooth(5f * pace, 24f * pace, t);
        float show = Curves.smooth(0.4f * pace, 2.5f * pace, t);
        if (show <= 0f) {
            return;
        }
        for (int i = 0; i < dome.length; i += DOME) {
            float way = dome[i + 1] + 0.030f * t / pace;
            way -= (float) Math.floor(way);
            float near = (float) Math.sqrt(way);
            float edge = Curves.unit(way * 9f) * Curves.unit((1f - way) * 5f);
            float out = (wide + thick * 0.25f) * near;
            float lift = thick * (0.98f - 0.42f * near * near) * (0.86f + 0.2f * dome[i + 4]);
            float cosA = Curves.cos(dome[i]);
            float sinA = Curves.sin(dome[i]);
            float size = thick * 0.29f * dome[i + 2] * (0.8f + 0.2f * edge);
            float heat = Curves.unit(1.02f - t / (pace * (7.0f + 9.0f * dome[i + 4])));
            float wear = 0.05f + 0.78f * Curves.unit((age - 0.32f - 0.25f * dome[i + 3]) / 0.62f);
            float tone = Curves.mix(0.64f, 1.16f, pale) * (0.86f + 0.28f * dome[i + 4]);
            float lit = shine * 0.35f;
            frame.puffs.add(cx + cosA * out, cy + lift, cz + sinA * out, size, dome[i + 3] * 6.28f, dome[i + 3], wear, heat,
                    Puffs.pack(smokeR * tone, smokeG * tone, smokeB * tone, ending * edge * show * 0.95f),
                    Puffs.packSigned(cosA * near * 0.6f, 0.85f, sinA * near * 0.6f, 0.52f),
                    Puffs.pack(c[0] * lit, c[1] * lit, c[2] * lit, fire.row()),
                    Puffs.pack(1f, 0f, Curves.mix(0.95f, 0.55f, pale), 0f));
        }
    }

    /** La tige : la poussiere du sol, aspiree derriere la boule de feu. */
    private void drawStem(Frame frame, float t, float ox, float oy, float oz, float high, float wide, float thick,
                          float driftX, float driftZ, float ending, float shine, float[] c) {
        float show = Curves.smooth(0.7f * pace, 2.4f * pace, t);
        if (show <= 0f || !ground.near()) {
            return;
        }
        float foot = Curves.mix(pitBefore, pit, Curves.unit(t * 20f - this.age));
        float head = high - thick * 0.30f;
        float tall = Math.max(head - foot, 1f);
        float age = Curves.unit(t / life);
        float speed = 0.105f / pace * (1f - 0.65f * Curves.smooth(12f * pace, 40f * pace, t));
        float girth = unit * (8.5f + 7.5f * Curves.drag(t, 0.10f / pace));
        for (int i = 0; i < stem.length; i += STEM) {
            float way = stem[i + 1] + t * speed * stem[i + 5];
            way -= (float) Math.floor(way);
            float edge = Curves.unit(way * 14f) * Curves.unit((1f - way) * 8f);
            float flare = 1f - way;
            float neck = girth * (0.62f + 1.9f * flare * flare * flare * flare + 0.75f * way * way * way) * (0.55f + 0.45f * stem[i + 2]);
            float spin = stem[i] + t * 0.10f / pace + way * 1.1f;
            float cosA = Curves.cos(spin);
            float sinA = Curves.sin(spin);
            float bend = way * way;
            float size = girth * (0.40f + 0.30f * flare * flare + 0.16f * way) * stem[i + 3];
            float heat = 0.95f * Curves.unit(1.15f - t / (15f * pace)) * Curves.unit(way * 1.5f - 0.62f + 0.3f * stem[i + 4]);
            float wear = 0.06f + 0.80f * Curves.unit((age - 0.22f - 0.25f * stem[i + 4]) / 0.55f);
            float earth = 0.75f - 0.45f * way;
            float tone = 0.80f + 0.25f * stem[i + 4];
            float lit = shine * way * way * 0.75f;
            frame.puffs.add(ox + driftX * bend + cosA * neck, oy + foot + way * tall, oz + driftZ * bend + sinA * neck, size,
                    stem[i + 4] * 6.28f + t * 0.06f, stem[i + 4], wear, heat,
                    Puffs.pack(Curves.mix(smokeR, ground.r * 0.78f, earth) * tone, Curves.mix(smokeG, ground.g * 0.78f, earth) * tone,
                            Curves.mix(smokeB, ground.b * 0.78f, earth) * tone, ending * edge * show * 0.94f),
                    Puffs.packSigned(cosA, 0.10f, sinA, 0.66f),
                    Puffs.pack(c[0] * lit, c[1] * lit, c[2] * lit, fire.row()),
                    Puffs.pack(1f, 0f, 0.85f, 0f));
        }
    }

    /** La vague de poussiere qui deborde du cratere et court au ras du sol. */
    private void drawSurge(Frame frame, float t, float ox, float oy, float oz, float ending, float shine, float[] c) {
        if (!ground.near()) {
            return;
        }
        float far = unit * (14f + 128f * Curves.drag(t - 0.2f * pace, 0.20f / pace));
        for (int i = 0; i < surge.length; i += SURGE) {
            float end = pace * (13f + 15f * surge[i + 5]);
            if (t > end) {
                continue;
            }
            float old = t / end;
            float out = far * (0.05f + 0.95f * surge[i + 1]) * (0.88f + 0.12f * Curves.sin(surge[i] * 5f + 1f) + 0.08f * Curves.sin(surge[i] * 11f));
            float size = unit * (5f + 10.5f * Curves.drag(t, 0.16f / pace)) * surge[i + 2] * (0.70f + 0.40f * surge[i + 1]);
            float cosA = Curves.cos(surge[i]);
            float sinA = Curves.sin(surge[i]);
            float up = ground.height(surge[i], out) - (float) y + size * (0.15f + 0.65f * surge[i + 4]);
            float fade = Curves.smooth(0.15f, 0.8f * pace, t) * (1f - Curves.smooth(0.22f, 1f, old)) * 0.80f;
            float lit = shine * 0.75f * Curves.unit(1.3f - out / (90f * unit));
            float tone = 0.74f + 0.26f * surge[i + 4];
            frame.puffs.add(ox + cosA * out, oy + up, oz + sinA * out, size, surge[i + 3] * 6.28f - t * 0.05f, surge[i + 3],
                    0.10f + 0.66f * old, 0f,
                    Puffs.pack(ground.r * tone, ground.g * tone, ground.b * tone, fade * ending),
                    Puffs.packSigned(cosA * 0.6f, 0.75f, sinA * 0.6f, 0.22f),
                    Puffs.pack(c[0] * lit, c[1] * lit, c[2] * lit, fire.row()),
                    Puffs.pack(1f, 0f, 0.70f, 0f));
        }
    }

    /** La poussiere soulevee par l'onde, au moment ou elle passe. */
    private void drawRing(Frame frame, float t, float ox, float oy, float oz) {
        if (!ground.near()) {
            return;
        }
        for (int i = 0; i < ring.length; i += RING) {
            boolean rides = ring[i + 5] < 0.62f;
            float out;
            float old;
            float size;
            float left;
            float since;
            if (rides) {
                // portees par le front : un mur bas de poussiere qui court
                out = 6f * unit + FRONT * t - (4f + 22f * ring[i + 1]) * (0.5f + 0.5f * unit);
                old = out / reach;
                if (out < 2f || old > 1f) {
                    continue;
                }
                left = 1f - 0.55f * old;
                since = t;
                size = (4.5f + 6f * old) * ring[i + 2] * (0.6f + 0.4f * Math.min(unit, 2f));
                old = old * old;
            } else {
                out = reach * ring[i + 1];
                since = t - out / FRONT;
                float end = 2.8f * ring[i + 4] + 0.6f * pace;
                if (since < 0f || since > end) {
                    continue;
                }
                old = since / end;
                left = 1f - 0.65f * ring[i + 1];
                size = (2.4f + 6.5f * Curves.drag(since, 1.1f)) * ring[i + 2] * (0.6f + 0.4f * Math.min(unit, 2f)) * left;
                out += 9f * left * Curves.drag(since, 1.4f);
            }
            float cosA = Curves.cos(ring[i]);
            float sinA = Curves.sin(ring[i]);
            float up = ground.height(ring[i], out) - (float) y + size * 0.35f;
            float fade = Curves.unit(since / 0.10f) * (1f - Curves.smooth(0.15f, 1f, old)) * (rides ? 0.40f : 0.40f) * left;
            frame.puffs.add(ox + cosA * out, oy + up, oz + sinA * out, size, ring[i + 3] * 6.28f, ring[i + 3],
                    0.18f + 0.6f * old, 0f, Puffs.pack(ground.r * 1.05f, ground.g * 1.05f, ground.b * 1.05f, fade),
                    Puffs.packSigned(cosA * 0.4f, 0.9f, sinA * 0.4f, 0.4f), Puffs.pack(0f, 0f, 0f, fire.row()),
                    Puffs.pack(1f, 0f, 0.4f, 0f));
        }
    }

    /** Les couronnes de vapeur : l'air humide se condense en jupe sous le chapeau, une fois qu'il est passe. */
    private void drawVapor(Frame frame, float t, float cx, float oy, float cz, float high, float wide, float thick) {
        for (int i = 0; i < vapor.length; i += VAPOR) {
            int which = (int) vapor[i + 1];
            // l'instant ou le dessous du chapeau franchit cette altitude, d'apres la montee de draw()
            float start = pace * (4.6f + 4.6f * which);
            float since = t - start;
            float end = pace * (9f + 3f * which);
            if (since < 0f || since > end) {
                continue;
            }
            float old = since / end;
            float level = base + unit * (30f + 27f * which);
            float open = Curves.drag(since, 0.42f / pace);
            float out = unit * (13f + (50f + 13f * which) * open * (0.45f + 0.55f * (float) Math.sqrt(vapor[i + 4])));
            float size = unit * (10f + 10f * old) * vapor[i + 3];
            float cosA = Curves.cos(vapor[i]);
            float sinA = Curves.sin(vapor[i]);
            float fade = Curves.smooth(0f, 0.20f, old) * (1f - Curves.smooth(0.30f, 1f, old)) * 0.055f * humid;
            float up = level + vapor[i + 5] * unit * 5f - unit * 9f * open * open;
            frame.puffs.add(cx + cosA * out, oy + up, cz + sinA * out, size, vapor[i + 4] * 6.28f, vapor[i + 4], 0.16f + 0.45f * old, 0f,
                    Puffs.pack(0.95f, 0.96f, 0.98f, fade), Puffs.packSigned(0f, 1f, 0f, 0.5f), Puffs.pack(0f, 0f, 0f, fire.row()),
                    Puffs.pack(1f, 0f, 0.12f, 0f));
        }
    }

    /** La cendre et les braises qui retombent autour du joueur, s'il est pres du cratere. */
    private void drawAsh(Frame frame, float t, float ox, float oy, float oz, float ending) {
        float start = 7f * pace;
        float flat = (float) Math.sqrt(ox * ox + oz * oz);
        float near = Curves.unit(1.35f - flat / (190f * unit));
        if (ash.length == 0 || t < start || near <= 0f) {
            return;
        }
        float show = Curves.smooth(start, start + 6f, t) * near * ending;
        float box = 26f;
        for (int i = 0; i < ash.length; i += ASH) {
            float fall = 0.9f + 0.7f * ash[i + 3];
            // chaque flocon a sa place dans le monde ; on montre le voisinage de la camera
            float px = wrap((float) (ash[i] * box + windX * t * 1.6f + Curves.sin(t * 0.8f + ash[i + 4] * 30f) * 0.5f - frame.camX % box), box);
            float py = wrap((float) (ash[i + 1] * box - fall * t - frame.camY % box), box);
            float pz = wrap((float) (ash[i + 2] * box + windZ * t * 1.6f + Curves.cos(t * 0.7f + ash[i + 4] * 20f) * 0.5f - frame.camZ % box), box);
            float dist = (float) Math.sqrt(px * px + py * py + pz * pz);
            float fade = show * Curves.unit((box * 0.5f - dist) * 0.25f) * Curves.unit(dist - 0.4f);
            if (fade <= 0.01f) {
                continue;
            }
            boolean live = ash[i + 4] > 0.82f && t < start + 26f * pace;
            float blink = live ? 0.42f + 0.30f * Curves.sin(t * 7f + ash[i + 4] * 90f) : 0f;
            float gray = 0.16f + 0.30f * ash[i + 3];
            frame.sparks.add(px, py, pz, 0.022f * ash[i + 3] + 0.012f, 0f, ash[i + 4], 0f, blink,
                    Puffs.pack(gray, gray, gray, fade * 0.9f), 0, Puffs.pack(0f, 0f, 0f, fire.row()), Puffs.pack(1f, 0.1f, 0f, Puffs.FLAKE / 255f));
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
