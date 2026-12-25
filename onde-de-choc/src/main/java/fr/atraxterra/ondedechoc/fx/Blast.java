package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.Settings;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Une explosion ordinaire, d'une grenade a un missile : des explosions simulees, posees les
 * unes devant les autres pour leur donner du volume, la terre qui jaillit, la poussiere qui
 * court sur le relief, les etincelles et les morceaux du sol.
 */
public final class Blast extends Effect {

    private static final int DUST = 5;
    private static final int SPARK = 5;
    private static final float[] SOOT = {0.375f, 0.35f, 0.33f};
    private static final float[] SPRAY = {0.70f, 0.76f, 0.80f};

    private final float radius;
    /** L'echelle de temps : une grosse explosion se deploie plus lentement (la meme loi que pour une chute). */
    private final float pace;
    private final float life;
    private final Fire fire;
    private final boolean clean;
    private final Ground ground;
    private final boolean wet;
    private final float seed;
    private final float windX;
    private final float windZ;
    private final float[] soil;
    private final Film film;
    private final boolean flip;
    /** Les explosions secondaires : place autour du centre, taille, retard. */
    private final float[] others = new float[3 * 4];
    private final float[] dusts;
    private final float[] sparks;
    private float sky = 1f;
    private float lamp;

    private Blast(ClientLevel level, double x, double y, double z, float radius, Fire fire, boolean clean) {
        super(level, x, y, z);
        this.radius = radius;
        this.pace = (float) Math.sqrt(radius / 5f);
        this.fire = fire;
        this.clean = clean;
        this.life = 6.4f * pace * Settings.share(Settings.LINGER);
        this.ground = new Ground(level, x, y, z, radius * 1.3f + 1f, radius * 3.4f, radius > 7f ? 48 : 24, radius > 7f ? 16 : 10);
        this.wet = ground.drowned;
        this.soil = new float[]{ground.r, ground.g, ground.b};
        Rng rng = new Rng(Double.doubleToLongBits(x * 31 + y) ^ Double.doubleToLongBits(z) ^ level.getGameTime());
        this.seed = rng.unit();
        this.film = rng.unit() < 0.55f ? Film.FIRE : Film.BURST;
        this.flip = rng.unit() < 0.5f;
        float to = (level.getGameTime() / 24000f + 0.7f) * 6.28f;
        float wind = rng.range(0.3f, 0.8f);
        this.windX = Curves.cos(to) * wind;
        this.windZ = Curves.sin(to) * wind;
        float first = rng.angle();
        for (int i = 0; i < others.length; i += 4) {
            float angle = first + i / 4 * 2.094f + rng.signed() * 0.4f;
            float out = rng.range(0.40f, 0.62f);
            others[i] = Curves.cos(angle) * out;
            others[i + 1] = Curves.sin(angle) * out;
            others[i + 2] = rng.range(0.46f, 0.66f);
            others[i + 3] = rng.range(0.02f, 0.10f);
        }
        dusts = new float[ground.near() ? 18 * DUST : 0];
        for (int i = 0; i < dusts.length; i += DUST) {
            dusts[i] = (i / (float) dusts.length + rng.signed() * 0.02f) * 6.2832f;
            dusts[i + 1] = i % (2 * DUST) == 0 ? rng.range(0.80f, 1.1f) : rng.range(0.35f, 0.75f);
            dusts[i + 2] = rng.range(0.70f, 1.35f);
            dusts[i + 3] = rng.unit();
            dusts[i + 4] = rng.range(0.7f, 1.1f);
        }
        sparks = new float[wet ? 0 : Math.round(Curves.clamp(20 + radius * 3f, 24, 80)) * SPARK];
        for (int i = 0; i < sparks.length; i += SPARK) {
            float up = ground.near() ? rng.range(0.05f, 1f) : rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            sparks[i] = Curves.cos(angle) * flat;
            sparks[i + 1] = up;
            sparks[i + 2] = Curves.sin(angle) * flat;
            sparks[i + 3] = rng.range(0.35f, 1.25f);
            sparks[i + 4] = rng.range(0.35f, 1f);
        }
        readLight();
    }

    /** @param radius le rayon de la boule de feu, en blocs */
    public static void start(ClientLevel level, double x, double y, double z, float radius, Fire fire) {
        launch(new Blast(level, x, y, z, Curves.clamp(radius, 1.2f, 45f), fire, false));
    }

    /** Presque sans suie : ce qui brule ici n'est pas du carburant. */
    public static void clean(ClientLevel level, double x, double y, double z, float radius, Fire fire) {
        launch(new Blast(level, x, y, z, Curves.clamp(radius, 1.2f, 45f), fire, true));
    }

    private static void launch(Blast blast) {
        Engine.add(blast);
        blast.throwBlocks();
        float size = blast.radius;
        Shake.from(blast.x, blast.y, blast.z, Curves.unit(0.35f + size * 0.030f), 14f + size * 7f, 0.35f + size * 0.05f);
        if (size > 10f) {
            Glare.from(blast.x, blast.y, blast.z, Curves.unit(size * 0.012f), size * 6f, 0.2f + size * 0.01f, 0xFFF1D8);
        }
    }

    /** Les morceaux du sol projetes : les particules de bloc du jeu, lancees plus fort. */
    private void throwBlocks() {
        if (!ground.near() || ground.water) {
            return;
        }
        BlockPos under = BlockPos.containing(x, ground.floor - 0.3, z);
        BlockState state = level.getBlockState(under);
        if (state.isAir()) {
            state = level.getBlockState(under.below());
        }
        if (state.isAir()) {
            return;
        }
        Rng rng = new Rng(under.asLong() ^ level.getGameTime());
        int count = Math.round(Curves.clamp(6 + radius * 3f, 8, 80));
        for (int i = 0; i < count; i++) {
            float angle = rng.angle();
            float out = rng.range(0.10f, 0.42f) * (float) Math.sqrt(radius);
            double vx = Curves.cos(angle) * out;
            double vy = rng.range(0.25f, 0.62f) * Math.sqrt(radius) * 0.8;
            double vz = Curves.sin(angle) * out;
            Particle piece = Minecraft.getInstance().particleEngine.createParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, state), x + vx, ground.floor + 0.3, z + vz, vx, vy, vz);
            if (piece != null) {
                piece.setParticleSpeed(vx, vy, vz);
                piece.scale(rng.range(1.2f, 3f));
                piece.setLifetime(30 + rng.below(40));
            }
        }
    }

    private void readLight() {
        BlockPos at = BlockPos.containing(x, y + radius * 0.6, z);
        if (wet) {
            // la gerbe se voit au-dessus de l'eau : c'est la qu'elle prend sa lumiere
            at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at);
        }
        sky = Math.max(level.getBrightness(LightLayer.SKY, at), level.getBrightness(LightLayer.SKY, BlockPos.containing(x, y + 1, z))) / 15f;
        lamp = level.getBrightness(LightLayer.BLOCK, at) / 15f;
    }

    @Override
    public void tick() {
        super.tick();
        if (age % 10 == 0) {
            readLight();
        }
    }

    @Override
    public boolean done() {
        return age / 20f > life;
    }

    /** L'instant du film : a l'allure de la simulation d'abord, puis au ralenti pour que la fumee s'attarde. */
    private float film(float t) {
        float s = t / pace + 0.03f;
        // au-dela, la fumee sort du cadre par le haut
        float end = ground.near() ? 4.3f : 2.8f;
        float slow = ground.near() ? 1.7f : 1.3f;
        float rest = Math.max(life / pace - slow, 0.1f);
        return s < slow ? s : slow + (end - slow) * Curves.drag((s - slow) / rest, 1.2f) / Curves.drag(1f, 1.2f);
    }

    @Override
    public void draw(Frame frame, float t) {
        float ox = (float) (x - frame.camX);
        float oy = (float) (y - frame.camY);
        float oz = (float) (z - frame.camZ);
        float foot = ground.near() ? oy + ground.floor - (float) y : oy;
        if (!wet) {
            lightUp(frame, t, ox, oy, oz);
        }
        float reach = radius * 10f;
        float front = 2f + t * 95f;
        if (front < reach && radius > 3f) {
            float left = 1f - front / reach;
            frame.shock(x, y, z, front, 0.6f + radius * 0.08f, 0.010f * left * left);
        }
        if (frame.behind(ox, oy, oz, radius * 6f)) {
            return;
        }
        float ending = 1f - Curves.smooth(0.50f, 1f, t / life);
        float leanX = windX * t * Curves.unit(t / pace) * 1.6f;
        float leanZ = windZ * t * Curves.unit(t / pace) * 1.6f;
        if (wet) {
            float s = t / pace * 0.9f;
            frame.reels.add(Film.DIRT, ox, foot, oz, radius * 1.15f, s, flip, 0f, 0f, SPRAY, SPRAY, 0.95f * (1f - Curves.smooth(1.4f, 3.3f, s)), 0f, fire, sky, lamp);
            frame.reels.add(Film.DIRT, ox, foot, oz, radius * 0.8f, s * 1.1f, !flip, 0f, 0f, SPRAY, SPRAY, 0.85f * (1f - Curves.smooth(1.4f, 3.3f, s)), 0f, fire, sky, lamp);
        } else {
            drawFire(frame, t, ox, foot, oz, ending, leanX, leanZ);
        }
        drawDust(frame, t, ox, oy, oz);
        drawSparks(frame, t, ox, oy, oz);
    }

    private void drawFire(Frame frame, float t, float ox, float foot, float oz, float ending, float leanX, float leanZ) {
        float s = film(t);
        float clear = (clean ? 0.45f : 1f) * ending;
        Film second = film == Film.FIRE ? Film.BURST : Film.FIRE;
        if (ground.near()) {
            float mud = t / pace;
            if (!ground.water || radius > 4f) {
                frame.reels.add(Film.DIRT, ox, foot, oz, radius * 0.92f, mud, !flip, 0f, 0f, soil, soil, 1f - Curves.smooth(1.5f, 3.2f, mud), 0f, fire, sky, lamp);
            }
            frame.reels.add(film, ox, foot, oz, radius, s, flip, leanX, leanZ, SOOT, soil, clear, 1f, fire, sky, lamp);
            for (int i = 0; i < others.length * frame.detail; i += 4) {
                float late = s - others[i + 3];
                // elles donnent du volume au feu, puis se fondent dans la colonne
                float merge = 1f - Curves.smooth(1.0f, 2.2f, s);
                // le tout debut du film n'est qu'une bille blanche : a cote de l'explosion deja ouverte, elle se verrait
                if (late > 0.075f && merge > 0f) {
                    frame.reels.add(i % 8 == 0 ? second : film, ox + others[i] * radius, foot, oz + others[i + 1] * radius, radius * others[i + 2], late,
                            (i & 4) == 0 != flip, leanX * 0.7f, leanZ * 0.7f, SOOT, soil, clear * merge, 1f, fire, sky, lamp);
                }
            }
        } else {
            frame.reels.aloft(Film.AIR, ox, foot, oz, radius, s, flip, leanX, leanZ, SOOT, clear, 1f, fire, sky, lamp);
            float merge = 1f - Curves.smooth(1.0f, 2.2f, s);
            if (merge > 0f) {
                // une seconde, plus petite et retournee, pour l'epaisseur
                frame.reels.aloft(Film.AIR, ox + others[0] * radius * 0.5f, foot + radius * 0.1f, oz + others[1] * radius * 0.5f, radius * 0.7f,
                        Math.max(0f, s - others[3]), !flip, leanX, leanZ, SOOT, clear * merge, 1f, fire, sky, lamp);
            }
        }
    }

    private void lightUp(Frame frame, float t, float ox, float oy, float oz) {
        float flash = Curves.pulse(t, 0.015f, 0.055f + 0.035f * pace);
        float ember = Curves.pulse(t, 0.05f, 0.80f * pace);
        float flicker = 0.88f + 0.12f * Curves.sin(t * 47f + seed * 40f);
        float[] c = Tones.of(fire);
        // le feu monte : il eclaire le sol de plus en plus de haut
        float high = radius * (0.7f + 0.8f * Curves.drag(t / pace, 0.8f));
        frame.light(x, y + high, z, radius, c, flash * 24f + ember * 15f * flicker);
        if (flash > 0.01f) {
            // l'eblouissement de l'objectif, au tout premier instant
            frame.glows.glow(ox, oy + radius * 0.3f, oz, radius * (2.0f + t * 5f), Tones.pale(c, 0.6f), flash * flash * 1.5f);
        }
    }

    /** La couronne de poussiere : elle suit le relief, vite d'abord, puis elle retombe. */
    private void drawDust(Frame frame, float t, float ox, float oy, float oz) {
        for (int i = 0; i < dusts.length * frame.detail; i += DUST) {
            float s = t / pace * dusts[i + 4];
            if (s > Film.DUST.length()) {
                continue;
            }
            float out = radius * (0.45f + 1.95f * dusts[i + 1] * Curves.drag(t, 2.4f / pace));
            float py = ground.height(dusts[i], out) - (float) y;
            float[] color = wet || ground.water ? SPRAY : soil;
            frame.reels.add(Film.DUST, ox + Curves.cos(dusts[i]) * out, oy + py, oz + Curves.sin(dusts[i]) * out, radius * 0.36f * dusts[i + 2],
                    0.12f + s * 0.95f, dusts[i + 3] < 0.5f, 0f, 0f, color, color, (wet ? 0.35f : 0.60f) * (1f - Curves.smooth(1.0f, 3.2f, s)), 0f, fire, sky, lamp);
        }
    }

    private void drawSparks(Frame frame, float t, float ox, float oy, float oz) {
        int count = Math.round(sparks.length / SPARK * frame.detail);
        float push = 4.4f * radius / pace;
        float brake = 2.1f / pace;
        for (int k = 0; k < count; k++) {
            int i = k * SPARK;
            float end = (0.45f + 1.15f * sparks[i + 4]) * (0.55f + 0.45f * pace);
            if (t > end) {
                continue;
            }
            float speed = push * sparks[i + 3];
            float went = speed * Curves.drag(t, brake) / brake;
            float now = speed * (float) Math.exp(-brake * t);
            float py = sparks[i + 1] * went - 4.5f * t * t;
            if (ground.near() && py + y < ground.floor) {
                continue;
            }
            float vx = sparks[i] * now;
            float vy = sparks[i + 1] * now - 9f * t;
            float vz = sparks[i + 2] * now;
            float v = (float) Math.sqrt(vx * vx + vy * vy + vz * vz) + 0.001f;
            float thin = 0.016f + 0.005f * (float) Math.sqrt(radius);
            float left = 1f - t / end;
            frame.sparks.streak(ox + sparks[i] * went, oy + py, oz + sparks[i + 2] * went, thin, Curves.clamp(v * 0.013f / thin, 1.5f, 24f),
                    vx / v, vy / v, vz / v, 0.32f + 0.46f * left, Curves.unit(left * 2.5f) * (0.75f + 0.25f * Curves.sin(t * 60f + i)), fire);
        }
    }
}
