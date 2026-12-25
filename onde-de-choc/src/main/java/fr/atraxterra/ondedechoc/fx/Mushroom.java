package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.client.Glare;
import fr.atraxterra.ondedechoc.client.Shake;
import fr.atraxterra.ondedechoc.compat.Flywheel;
import fr.atraxterra.ondedechoc.engine.Brush;
import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.engine.Effect;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Frame;
import fr.atraxterra.ondedechoc.engine.Ground;
import fr.atraxterra.ondedechoc.engine.Rng;
import fr.atraxterra.ondedechoc.render.Fire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Le champignon d'une bombe nucleaire : l'etoile, la boule de feu qui monte et s'enroule en
 * anneau, la tige qu'elle aspire, la poussiere que l'onde souleve, les couronnes de vapeur,
 * puis la fumee qui se dechire.
 *
 * <p>Tout est calcule d'apres l'age : un joueur qui arrive au milieu voit le champignon tel
 * qu'il est a cet instant, sans rejouer ce qui precede.
 */
public final class Mushroom extends Effect {

    /** L'onde de choc avance de tant de blocs par seconde. */
    public static final float FRONT = 75f;

    /** Une bouffee du chapeau : sa place autour de l'anneau, puis dans son epaisseur. */
    private record Cap(float along, float turn, float depth, float size, int drawing, float cool, float end) {
    }

    /** Une bouffee du dessus du chapeau, la ou l'anneau laisserait un trou. */
    private record Crown(float along, float way, float size, int drawing, float cool, float end) {
    }

    private record Stem(float angle, float way, float out, float size, int drawing, float speed, float cool) {
    }

    /** La poussiere : celle du cratere, ou celle que l'onde souleve en passant. */
    private record Dust(float angle, float out, float size, int drawing, float end, float lift) {
    }

    private record Vapor(float angle, int which, float size, int drawing, float lift) {
    }

    private final float scale;
    /** L'unite de longueur : 1 pour une bombe de rayon 100. */
    private final float unit;
    /** L'unite de temps. */
    private final float pace;
    private float life;
    private final Fire fire;
    private final int palette;
    private final int dark;
    private final Ground ground;
    private final float base;
    private final float reach;
    private final float windX;
    private final float windZ;
    private final int seed;
    private final List<Cap> cap = new ArrayList<>();
    private final List<Crown> crown = new ArrayList<>();
    private final List<Stem> stem = new ArrayList<>();
    private final List<Dust> surge = new ArrayList<>();
    private final List<Dust> ring = new ArrayList<>();
    private final List<Vapor> vapor = new ArrayList<>();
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
        this.palette = fire == Fire.COLD ? Brush.SPRAY : Brush.SMOKE;
        this.dark = fire == Fire.COLD || fire == Fire.DIGAMMA ? 1 : 2;
        this.reach = 16f + 304f * unit;
        this.ground = new Ground(level, x, y, z, 12f + 30f * unit, reach, 72, 28);
        if (ground.partial() && ModList.get().isLoaded("crankshaft")) {
            this.relief = Flywheel.relief(x, z, reach);
        }
        this.base = ground.near() ? ground.floor - (float) y : 0f;
        this.deep = base;
        this.pit = base;
        this.pitBefore = base;

        Rng rng = new Rng(Double.doubleToLongBits(x * 17 + z) ^ Double.doubleToLongBits(y));
        this.seed = rng.below(200);
        float to = (level.getGameTime() / 24000f + 0.7f) * 6.28f;
        float wind = rng.range(0.4f, 0.8f);
        this.windX = Curves.cos(to) * wind;
        this.windZ = Curves.sin(to) * wind;

        // trois tailles : les masses au coeur, les bosses en surface, les petites sur le contour
        cap(rng, 60, 0.50f, 0.66f, 0.45f, 0.72f);
        cap(rng, 170, 0.28f, 0.44f, 0.74f, 0.96f);
        cap(rng, 150, 0.13f, 0.22f, 0.98f, 1.14f);
        for (int i = 0; i < 64; i++) {
            crown.add(new Crown(rng.angle(), rng.unit(), rng.range(0.34f, 0.56f), rng.below(32), rng.unit(), rng.unit()));
        }
        for (int i = 0; i < 96; i++) {
            stem.add(new Stem(rng.angle(), (i + 0.5f) / 96f, rng.range(0.4f, 1f), rng.range(0.75f, 1.35f), rng.below(32), rng.range(0.85f, 1.15f), rng.unit()));
        }
        if (ground.near()) {
            for (int i = 0; i < 150; i++) {
                surge.add(new Dust((i / 150f * 5f + rng.signed() * 0.015f) * 6.2832f, (float) Math.sqrt(rng.unit()), rng.range(0.6f, 1.35f), rng.below(32),
                        rng.range(0.6f, 1f), rng.unit()));
            }
            for (int i = 0; i < 240; i++) {
                ring.add(new Dust((i + rng.signed() * 0.3f) / 240f * 6.2832f, rng.unit(), rng.range(0.6f, 1.4f), rng.below(32), 1f, 0f));
            }
        }
        float rain = level.getBiome(BlockPos.containing(x, y, z)).value().getModifiedClimateSettings().downfall();
        for (int i = 0; i < (rain < 0.12f || scale < 0.2f ? 0 : 150); i++) {
            vapor.add(new Vapor((i + rng.signed() * 0.4f) / 75f * 6.2832f, i % 2, rng.range(0.7f, 1.3f), rng.below(32), rng.signed()));
        }
        ash = new float[scale < 0.2f ? 0 : 220 * 5];
        for (int i = 0; i < ash.length; i++) {
            ash[i] = rng.unit();
        }
    }

    private void cap(Rng rng, int count, float least, float most, float in, float out) {
        for (int i = 0; i < count; i++) {
            cap.add(new Cap(rng.angle(), rng.angle(), rng.range(in, out), rng.range(least, most), rng.below(32), rng.unit(), rng.unit()));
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

    /** L'usure d'une bouffee du nuage a la fin de sa vie ; {@code late} de 0 a 1 la fait partir plus ou moins tard. */
    private float torn(float beat, float late) {
        return Math.max(0f, beat - life * (0.50f + 0.20f * late)) / (life * 0.28f);
    }

    @Override
    public void draw(Frame frame, float t) {
        // la hauteur du coeur, le rayon de l'anneau et son epaisseur
        float high = base + unit * (10f + 128f * Curves.drag(t - 0.2f * pace, 0.125f / pace) + 0.16f * t);
        float wide = unit * (5f + 46f * Curves.drag(t - 0.3f * pace, 0.115f / pace) + 0.20f * t);
        float thick = unit * (22f * Curves.drag(t, 4f / pace) + 9f * Curves.drag(t, 0.12f / pace) + 0.05f * t);
        float driftX = windX * t * 0.6f;
        float driftZ = windZ * t * 0.6f;

        float glow = 5f * Curves.pulse(t, 0.05f, 0.5f * pace) + 2.6f * Curves.pulse(t, 0.4f * pace, 4f * pace);
        frame.light(x + driftX, y + high, z + driftZ, 100f + 300f * unit, fire, glow);
        // son propre feu eclaire sa fumee et sa poussiere, comme une torche
        Brush brush = frame.brush(x, y, z, unit, fire, 1f, Curves.unit(1.15f - t / (11f * pace)));
        float beat = Frame.beat(t);
        drawAsh(frame, brush, t);
        if (frame.behind(x, y + high * 0.5, z, high + wide + thick * 2f + reach)) {
            return;
        }
        float flash = 0.22f * pace;
        if (t < flash) {
            brush.star(0f, base + 20f * unit, 0f, unit * (t < flash / 2 ? 70f : 86f), 0.34f, 13, seed);
            if (t < flash / 2) {
                return;
            }
        }
        drawCap(frame, brush, t, beat, high, wide, thick, driftX, driftZ);
        drawStem(frame, brush, t, beat, high, thick, driftX, driftZ);
        drawSurge(frame, brush, t, beat);
        drawRing(brush, t);
        drawVapor(brush, t, beat, driftX, driftZ);
    }

    private int base(float beat) {
        return dark + (beat < 8f * pace ? 0 : beat < 17f * pace ? 1 : 2);
    }

    private void drawCap(Frame frame, Brush brush, float t, float beat, float high, float wide, float thick, float driftX, float driftZ) {
        float roll = 6.5f * Curves.drag(t, 0.085f / pace);
        float grown = Curves.drag(t, 9f / pace);
        float glow = Curves.unit(1.05f - beat / (15f * pace));
        int base = base(beat);
        for (int i = 0; i < cap.size() * frame.share; i++) {
            Cap puff = cap.get(i);
            float worn = torn(beat, puff.end);
            if (worn >= 1f) {
                continue;
            }
            // l'anneau tourne sur lui-meme : le centre monte, le bord redescend
            float turn = puff.turn - roll * (1.2f - 0.4f * puff.depth);
            float cosT = Curves.cos(turn);
            float sinT = Curves.sin(turn);
            float cosA = Curves.cos(puff.along);
            float sinA = Curves.sin(puff.along);
            float out = wide + thick * puff.depth * cosT;
            float up = thick * puff.depth * sinT * (sinT > 0f ? 0.95f : 0.62f);
            float heat = Curves.unit(1.12f - beat / (pace * (5.2f + 7f * (1f - Math.min(puff.depth, 1f)) + 6.5f * puff.cool)));
            // le dessous reste rouge : c'est la que l'air chaud entre
            heat = Math.max(heat, 0.70f * Curves.unit(0.25f - sinT * 0.8f) * Curves.unit(1.3f - beat / (17f * pace)) * (0.5f + 0.5f * puff.cool));
            brush.puff(driftX + cosA * out, high + up, driftZ + sinA * out, thick * puff.size * grown, puff.drawing, worn, heat,
                    glow * Curves.unit(0.35f - sinT), palette, base, cosA * cosT, sinT, sinA * cosT, 0.48f);
        }
        // sur le dessus, la fumee nait au centre et glisse vers le bord
        for (int i = 0; i < crown.size() * frame.share; i++) {
            Crown puff = crown.get(i);
            float worn = torn(beat, puff.end);
            if (worn >= 1f) {
                continue;
            }
            float way = puff.way + 0.030f * t / pace;
            way -= (float) Math.floor(way);
            float near = (float) Math.sqrt(way);
            float cosA = Curves.cos(puff.along);
            float sinA = Curves.sin(puff.along);
            float out = wide * near;
            float up = thick * (0.70f - 0.18f * way);
            float size = thick * puff.size * grown * Curves.unit(way * 12f) * Curves.unit((1f - way) * 8f);
            float heat = Curves.unit(1.10f - beat / (pace * (4.6f + 5f * puff.cool)));
            brush.puff(driftX + cosA * out, high + up, driftZ + sinA * out, size, puff.drawing, worn, heat, 0f, palette, base,
                    cosA * near * 0.6f, 0.9f, sinA * near * 0.6f, 0.42f);
        }
    }

    /** La tige : la poussiere du sol, aspiree derriere la boule de feu. */
    private void drawStem(Frame frame, Brush brush, float t, float beat, float high, float thick, float driftX, float driftZ) {
        float show = Curves.smooth(0.6f * pace, 2.2f * pace, t);
        if (show <= 0f || !ground.near()) {
            return;
        }
        float foot = Curves.mix(pitBefore, pit, Curves.unit(t * 20f - age));
        float tall = Math.max(high - thick * 0.25f - foot, 1f);
        float girth = unit * (9f + 7f * Curves.drag(t, 0.12f / pace));
        int base = base(beat);
        for (int i = 0; i < stem.size() * frame.share; i++) {
            Stem puff = stem.get(i);
            float worn = torn(beat, puff.cool * 0.8f);
            if (worn >= 1f) {
                continue;
            }
            float way = puff.way + t * 0.085f / pace * puff.speed;
            way -= (float) Math.floor(way);
            float low = 1f - way;
            float neck = girth * (0.50f + 1.1f * low * low * low * low + 0.7f * way * way * way) * (0.45f + 0.55f * puff.out) * show;
            float spin = puff.angle + t * 0.10f / pace + way;
            float cos = Curves.cos(spin);
            float sin = Curves.sin(spin);
            float bend = way * way;
            float size = girth * (0.56f + 0.44f * low * low * low + 0.20f * way) * puff.size;
            float px = driftX * bend + cos * neck;
            float py = foot + way * tall;
            float pz = driftZ * bend + sin * neck;
            // le pied est encore de la poussiere, le haut deja de la fumee
            if (way < 0.10f + 0.12f * puff.cool) {
                brush.dust(px, py, pz, size, puff.drawing, worn, 0f, ground, cos, 0.05f, sin, 0.38f);
            } else {
                float heat = Curves.unit(1.15f - beat / (13f * pace)) * Curves.unit(way * 1.7f - 0.75f + 0.3f * puff.cool);
                brush.puff(px, py, pz, size, puff.drawing, worn, heat, Curves.unit(1f - beat / (12f * pace)) * way * way * 0.9f, palette, base,
                        cos, 0.05f, sin, 0.38f);
            }
        }
    }

    /** La vague de poussiere qui deborde du cratere et court au ras du sol. */
    private void drawSurge(Frame frame, Brush brush, float t, float beat) {
        float far = unit * (16f + 112f * Curves.drag(t - 0.1f * pace, 0.24f / pace));
        for (int i = 0; i < surge.size() * frame.share; i++) {
            Dust dust = surge.get(i);
            float end = pace * (15f + 9f * dust.end);
            if (t > end) {
                continue;
            }
            float out = far * (0.10f + 0.90f * dust.out);
            float size = unit * (5f + 9f * Curves.drag(t, 0.2f / pace)) * dust.size;
            float cos = Curves.cos(dust.angle);
            float sin = Curves.sin(dust.angle);
            float py = ground.height(dust.angle, out) - (float) y + size * (0.25f + 0.6f * dust.lift);
            float under = Math.max(0f, 0.62f - t / (7f * pace)) * Curves.unit(1.3f - out / (60f * unit));
            brush.dust(cos * out, py, sin * out, size, dust.drawing, Math.max(0f, (beat / end - 0.35f) / 0.65f), under, ground, cos, 0.3f, sin, 0.16f);
        }
    }

    /** La poussiere que le front de l'onde pousse devant lui. */
    private void drawRing(Brush brush, float t) {
        for (Dust dust : ring) {
            float out = 8f * unit + FRONT * t - dust.out * 10f;
            float old = out / reach;
            if (out < 4f || old > 1f) {
                continue;
            }
            float cos = Curves.cos(dust.angle);
            float sin = Curves.sin(dust.angle);
            float size = (3.2f + 4f * old) * dust.size * Curves.clamp(unit, 0.35f, 1.6f);
            float py = ground.height(dust.angle, out) - (float) y + size * 0.6f;
            brush.dust(cos * out, py, sin * out, size, dust.drawing, Math.max(0f, (old - 0.3f) / 0.7f), 0f, ground, cos, 0.3f, sin, 0.16f);
        }
    }

    /** Les couronnes de vapeur : l'air humide se condense autour du chapeau qui passe. */
    private void drawVapor(Brush brush, float t, float beat, float driftX, float driftZ) {
        for (Vapor puff : vapor) {
            float start = pace * (2.2f + 2.6f * puff.which);
            float last = 5.5f * pace;
            float since = t - start;
            if (since < 0f || since > last) {
                continue;
            }
            float cos = Curves.cos(puff.angle);
            float sin = Curves.sin(puff.angle);
            float out = unit * (20f + (62f + 16f * puff.which) * Curves.drag(since, 0.55f / pace));
            float py = base + unit * (52f + 34f * puff.which + puff.lift * 1.4f);
            brush.puff(driftX + cos * out, py, driftZ + sin * out, unit * (3f + 2.6f * Curves.drag(since, 0.9f / pace)) * puff.size, puff.drawing,
                    Math.max(0f, ((beat - start) / last - 0.35f) / 0.65f), 0f, 0f, Brush.SPRAY, 4, cos, 0.7f, sin, 0.4f);
        }
    }

    /** La cendre et les braises qui retombent autour du joueur, s'il est pres du cratere. */
    private void drawAsh(Frame frame, Brush brush, float t) {
        float start = 7f * pace;
        double dx = x - frame.camX;
        double dz = z - frame.camZ;
        float near = Curves.unit(1.35f - (float) Math.sqrt(dx * dx + dz * dz) / (190f * unit));
        if (ash.length == 0 || t < start || near <= 0f) {
            return;
        }
        // les flocons viennent et s'en vont un par un, au lieu de palir
        float show = Curves.smooth(start, start + 6f, t) * near * (1f - Curves.smooth(life * 0.6f, life, t));
        float box = 26f;
        for (int i = 0; i < ash.length * show; i += 5) {
            float px = wrap((float) (ash[i] * box + windX * t * 2f + Curves.sin(t * 0.8f + ash[i + 4] * 30f) * 0.5f - frame.camX % box), box);
            float py = wrap((float) (ash[i + 1] * box - (1.2f + 0.8f * ash[i + 3]) * t - frame.camY % box), box);
            float pz = wrap((float) (ash[i + 2] * box + windZ * t * 2f + Curves.cos(t * 0.7f + ash[i + 4] * 20f) * 0.5f - frame.camZ % box), box);
            boolean live = ash[i + 4] > 0.86f && t < start + 26f * pace;
            brush.ash(px, py, pz, 0.03125f * (ash[i + 3] > 0.7f ? 2f : 1f), 2 + (int) (ash[i + 3] * 4f), live ? 0.45f + 0.2f * ash[i] : 0f);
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
