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
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Une explosion ordinaire, d'une grenade a un missile. Un eclair, une boule de feu qui
 * s'ouvre et noircit, des eclats qui trainent leur fumee, une couronne de poussiere qui
 * court sur le sol, puis une colonne qui monte et s'effiloche.
 */
public final class Blast extends Effect {

    private static final int BALL = 10;
    private static final int DUST = 6;
    private static final int JET = 6;
    private static final int LINKS = 24;
    private static final int SPARK = 6;
    private static final int COLUMN = 6;

    private final float radius;
    /** L'echelle de temps : une grosse explosion se deploie plus lentement. */
    private final float pace;
    private final float life;
    private final Fire fire;
    private final Ground ground;
    private final boolean wet;
    private final float seed;
    private final float windX;
    private final float windZ;
    private float sky = 1f;
    private float lamp;

    private final float[] balls;
    private final float[] dusts;
    private final float[] jets;
    private final float[] sparks;
    private final float[] columns;

    /** La part de fumee : une charge d'antimatiere n'en laisse presque pas. */
    private final float smoke;

    private Blast(ClientLevel level, double x, double y, double z, float radius, Fire fire, float smoke) {
        super(level, x, y, z);
        this.radius = radius;
        this.pace = (float) Math.pow(radius / 5f, 0.55);
        this.life = (3.2f + 3.4f * pace) * Settings.share(Settings.LINGER);
        this.fire = fire;
        this.smoke = smoke;
        this.ground = new Ground(level, x, y, z, radius * 1.3f + 1f, radius * 3.4f, radius > 7f ? 48 : 24, radius > 7f ? 16 : 10);
        this.wet = ground.drowned;
        Rng rng = new Rng(Double.doubleToLongBits(x * 31 + y) ^ Double.doubleToLongBits(z) ^ level.getGameTime());
        this.seed = rng.unit();
        float wind = rng.range(0.25f, 0.8f);
        float to = (level.getGameTime() / 24000f + 0.7f) * 6.28f;
        this.windX = Curves.cos(to) * wind;
        this.windZ = Curves.sin(to) * wind;

        boolean low = ground.near();
        balls = new float[fit(34 + radius * 2.0f, 30, 100) * BALL];
        for (int i = 0; i < balls.length; i += BALL) {
            float up = low ? (float) Math.pow(rng.unit(), 0.75) : rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            balls[i] = Curves.cos(angle) * flat;
            balls[i + 1] = up * (wet ? 1.9f : 1f);
            balls[i + 2] = Curves.sin(angle) * flat;
            balls[i + 3] = 0.30f + 0.70f * (float) Math.pow(rng.unit(), 0.55);
            // les grosses bouffees au coeur, les petites en surface : la silhouette reste decoupee
            balls[i + 4] = rng.range(0.75f, 1.2f) * (1.30f - 0.62f * balls[i + 3]);
            balls[i + 5] = rng.range(0.45f, 1.45f) * (1.25f - 0.45f * balls[i + 3]);
            balls[i + 6] = rng.range(0.62f, 1f);
            balls[i + 7] = rng.unit();
            balls[i + 8] = rng.angle();
            balls[i + 9] = rng.signed() * 0.7f;
        }

        dusts = new float[low ? fit(30 + radius * 5f, 28, 200) * DUST : 0];
        for (int i = 0; i < dusts.length; i += DUST) {
            dusts[i] = (i / (float) dusts.length + rng.signed() * 0.02f) * 6.2832f * 5f;
            // surtout au front : la couronne doit se lire d'un trait, pas en flocons
            dusts[i + 1] = rng.unit() < 0.68f ? rng.range(0.78f, 1f) : rng.range(0.35f, 0.78f);
            dusts[i + 2] = rng.range(0.6f, 1.3f);
            dusts[i + 3] = rng.unit();
            dusts[i + 4] = rng.angle();
            dusts[i + 5] = rng.range(0.6f, 1f);
        }

        jets = new float[fit(4 + radius * 0.45f, 4, 14) * JET];
        for (int i = 0; i < jets.length; i += JET) {
            float angle = (i / (float) jets.length) * 6.2832f + rng.signed() * 0.35f;
            float rise = low ? rng.range(0.45f, 1.25f) : rng.range(-0.9f, 1.3f);
            jets[i] = Curves.cos(angle) * Curves.cos(rise);
            jets[i + 1] = Curves.sin(rise);
            jets[i + 2] = Curves.sin(angle) * Curves.cos(rise);
            jets[i + 3] = rng.range(0.6f, 1.15f);
            jets[i + 4] = rng.unit();
            jets[i + 5] = rng.range(0.7f, 1.2f);
        }

        sparks = new float[wet ? 0 : fit(26 + radius * 5f, 24, 170) * SPARK];
        for (int i = 0; i < sparks.length; i += SPARK) {
            float up = low ? rng.range(0.05f, 1f) : rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            sparks[i] = Curves.cos(angle) * flat;
            sparks[i + 1] = up;
            sparks[i + 2] = Curves.sin(angle) * flat;
            sparks[i + 3] = rng.range(0.35f, 1.25f);
            sparks[i + 4] = rng.range(0.35f, 1f);
            sparks[i + 5] = rng.unit();
        }

        columns = new float[low ? fit(20 + radius * 1.1f, 18, 50) * COLUMN : 0];
        for (int i = 0; i < columns.length; i += COLUMN) {
            columns[i] = rng.unit();
            columns[i + 1] = rng.signed();
            columns[i + 2] = rng.signed();
            columns[i + 3] = rng.range(0.75f, 1.3f);
            columns[i + 4] = rng.unit();
            columns[i + 5] = rng.angle();
        }
        readLight();
    }

    private static int fit(float wanted, int min, int max) {
        return Math.round(Curves.clamp(wanted, min, max));
    }

    /** @param radius le rayon de la boule de feu, en blocs */
    public static void start(ClientLevel level, double x, double y, double z, float radius, Fire fire) {
        float size = Curves.clamp(radius, 1.2f, 45f);
        launch(new Blast(level, x, y, z, size, fire, 1f), size);
    }

    /** Sans fumee noire, ou presque : ce qui brule ici n'est pas du carburant. */
    public static void clean(ClientLevel level, double x, double y, double z, float radius, Fire fire) {
        float size = Curves.clamp(radius, 1.2f, 45f);
        launch(new Blast(level, x, y, z, size, fire, 0.35f), size);
    }

    private static void launch(Blast blast, float size) {
        double x = blast.x;
        double y = blast.y;
        double z = blast.z;
        Engine.add(blast);
        blast.throwBlocks();
        Sounds.blast(x, y, z, size);
        Shake.from(x, y, z, Curves.unit(0.35f + size * 0.030f), 14f + size * 7f, 0.35f + size * 0.05f);
        if (size > 6f) {
            Glare.from(x, y, z, Curves.unit(size * 0.018f), size * 6f, 0.25f + size * 0.012f, 0xFFF1D8);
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
        int count = fit((6 + radius * 3f) * Settings.quality().detail, 4, 80);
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
        return age / 20f > life + 1.5f * pace;
    }

    @Override
    public void draw(Frame frame, float t) {
        float ox = (float) (x - frame.camX);
        float oy = (float) (y - frame.camY);
        float oz = (float) (z - frame.camZ);
        float far = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
        float detail = frame.detail * Curves.clamp(radius * 80f / (far + 1f), 0.35f, 1f);
        float burn = wet ? 0.18f : 1f;
        float hot = Curves.pulse(t, 0.02f, 0.30f * pace) * burn;

        if (burn > 0.5f) {
            lightUp(frame, t, ox, oy, oz);
        }
        float reach = radius * 13f;
        float front = 2f + t * 95f;
        if (front < reach) {
            float left = 1f - front / reach;
            frame.shock(x, y, z, front, 0.7f + radius * 0.10f, 0.020f * left * (float) Math.sqrt(left), 0.22f * left * left * Curves.unit(1f - t * 3f));
        }
        if (frame.behind(ox, oy, oz, radius * 6f)) {
            return;
        }
        drawBall(frame, t, ox, oy, oz, detail, burn, hot);
        drawJets(frame, t, ox, oy, oz, detail, burn);
        drawDust(frame, t, ox, oy, oz, detail, hot);
        drawColumn(frame, t, ox, oy, oz, detail);
        drawSparks(frame, t, ox, oy, oz, detail);
    }

    private void lightUp(Frame frame, float t, float ox, float oy, float oz) {
        float flash = Curves.pulse(t, 0.015f, 0.055f + 0.035f * pace);
        float ember = Curves.pulse(t, 0.05f, 0.42f * pace);
        float flicker = 0.88f + 0.12f * Curves.sin(t * 47f + seed * 40f);
        float[] c = tone();
        float light = flash * 4.5f + ember * 2.4f * flicker;
        frame.light(x, y + radius * 0.55f, z, 9f + radius * 8.5f, c[0] * light, c[1] * light, c[2] * light);
        int row = Puffs.pack(0, 0, 0, fire.row());
        int kind = Puffs.pack(1f, 1f, 0f, Puffs.GLOW / 255f);
        if (flash > 0.01f) {
            frame.puffs.add(ox, oy + radius * 0.3f, oz, radius * (2.2f + t * 6f), 0f, seed, 0f, flash * 1.5f,
                    Puffs.pack(Curves.mix(c[0], 1f, 0.6f), Curves.mix(c[1], 1f, 0.6f), Curves.mix(c[2], 1f, 0.6f), flash), 0, row, kind);
        }
        if (ember > 0.02f) {
            frame.puffs.add(ox, oy + radius * (0.4f + 0.5f * t / pace), oz, radius * 2.4f, 0f, seed, 0f, 0.20f * ember * flicker,
                    Puffs.pack(c[0], c[1], c[2], 1f), 0, row, kind);
        }
    }

    /** La couleur de la lumiere que ce feu jette. */
    private float[] tone() {
        return Tones.of(fire);
    }

    private void drawBall(Frame frame, float t, float ox, float oy, float oz, float detail, float burn, float hot) {
        int count = Math.max(8, Math.round(balls.length / BALL * Math.min(detail, 1f)));
        float bulk = detail < 1f ? 1f + (1f - detail) * 0.35f : 1f;
        float[] c = tone();
        float soot = Curves.smooth(0.1f * pace, 3.2f * pace, t);
        for (int k = 0; k < count; k++) {
            int i = k * BALL;
            float end = life * balls[i + 6];
            if (t > end) {
                continue;
            }
            float speed = balls[i + 3];
            float out = radius * (0.10f + 0.80f * speed * Curves.drag(t, 6.5f / pace));
            float lift = radius * (0.45f + 0.75f * balls[i + 6]) * 0.95f * Curves.drag(t - 0.15f * pace, 0.36f / pace);
            float swirl = radius * 0.16f * Curves.drag(t, 0.8f / pace);
            float px = balls[i] * out + swirl * Curves.sin(balls[i + 8] + t * 0.7f) + windX * t * Curves.unit(t / pace) * 1.4f;
            float py = balls[i + 1] * out * 0.88f + (wet ? 0f : lift) - (wet ? 2.6f * t * t : 0f);
            float pz = balls[i + 2] * out + swirl * Curves.cos(balls[i + 7] * 6f + t * 0.6f) + windZ * t * Curves.unit(t / pace) * 1.4f;
            float size = radius * (0.17f + 0.27f * Curves.drag(t, 4.2f / pace)) * balls[i + 4] * bulk + radius * 0.035f * t;
            float heat = Curves.unit(1f - t / (pace * balls[i + 5]));
            heat = (float) Math.pow(heat, 1.15) * burn;
            float fade = Curves.unit(t / 0.03f) * (1f - Curves.smooth(end * 0.55f, end, t)) * Curves.mix(smoke, 1f, heat);
            float wear = 0.03f + 0.74f * Curves.smooth(end * 0.08f, end, t);
            float crisp = Curves.mix(0.95f, 0.30f, Curves.smooth(0.35f * pace, 2.4f * pace, t));
            float tone = Curves.mix(0.085f, 0.30f, soot) * (0.85f + 0.3f * balls[i + 7]);
            float dirt = ground.near() ? 0.34f : 0f;
            float r = wet ? 0.88f : Curves.mix(tone, ground.r * 0.62f, dirt);
            float g = wet ? 0.93f : Curves.mix(tone, ground.g * 0.62f, dirt);
            float b = wet ? 0.96f : Curves.mix(tone, ground.b * 0.62f, dirt);
            float length = (float) Math.sqrt(px * px + py * py + pz * pz) + 0.001f;
            frame.puffs.add(ox + px, oy + py, oz + pz, size, balls[i + 8] + balls[i + 9] * Curves.drag(t, 0.9f / pace) * 1.6f, balls[i + 7], wear, heat,
                    Puffs.pack(r, g, b, fade * Curves.mix(0.97f, 0.82f, soot)),
                    Puffs.packSigned(px / length, py / length, pz / length, 0.42f),
                    Puffs.pack(c[0] * hot * 0.5f, c[1] * hot * 0.5f, c[2] * hot * 0.5f, fire.row()),
                    Puffs.pack(sky, lamp, wet ? 0.4f : crisp, 0f));
        }
    }

    /** Les eclats projetes : on ne voit que la fumee qu'ils laissent, encore en feu pres d'eux. */
    private void drawJets(Frame frame, float t, float ox, float oy, float oz, float detail, float burn) {
        float flight = 0.95f * pace;
        float push = 4.7f * radius / pace;
        float pull = 1.7f * radius / (pace * pace);
        int links = Math.max(6, Math.round(LINKS * Curves.clamp(detail, 0.35f, 1f)));
        for (int i = 0; i < jets.length; i += JET) {
            float speed = push * jets[i + 3];
            for (int k = 0; k < links; k++) {
                float share = (k + 0.5f) / links;
                float left = share * flight * jets[i + 5];
                float since = t - left;
                if (since < 0f) {
                    continue;
                }
                float last = (1.1f + 1.6f * (1f - share)) * pace;
                if (since > last) {
                    continue;
                }
                float went = Curves.drag(left, 1.5f / pace) * pace / 1.5f * speed;
                // chaque bouffee s'ecarte un peu du trajet, et n'a pas la taille de sa voisine : une trainee, pas un chapelet
                float odd = Curves.sin(k * 12.99f + jets[i + 4] * 78.2f);
                float even = Curves.sin(k * 7.31f + jets[i + 4] * 41.7f);
                float loose = radius * 0.030f * (1f + 2f * Curves.drag(since, 1.2f / pace));
                float px = jets[i] * went + windX * since + odd * loose;
                float py = jets[i + 1] * went - pull * left * left * 0.5f + radius * 0.10f * Curves.drag(since, 0.8f) + even * loose;
                float pz = jets[i + 2] * went + windZ * since - odd * even * loose;
                if (ground.near() && py + y < ground.floor - 0.5f) {
                    continue;
                }
                float size = radius * (0.100f - 0.060f * share) * (1f + 0.28f * odd) * (1f + 1.5f * Curves.drag(since, 1.6f / pace));
                float heat = 0.62f * Curves.unit(1f - since / (0.34f * pace)) * burn;
                float fade = (1f - Curves.smooth(last * 0.15f, last, since)) * 0.85f;
                float tone = Curves.mix(0.11f, 0.34f, Curves.unit(since / last));
                frame.puffs.add(ox + px, oy + py, oz + pz, size, jets[i + 4] * 6f + k, Curves.unit(jets[i + 4] * 0.5f + share * 0.5f),
                        0.08f + 0.6f * Curves.unit(since / last), heat,
                        wet ? Puffs.pack(0.9f, 0.95f, 0.98f, fade * 0.8f) : Puffs.pack(Curves.mix(tone, ground.r * 0.7f, 0.4f), Curves.mix(tone, ground.g * 0.7f, 0.4f), Curves.mix(tone, ground.b * 0.7f, 0.4f), fade),
                        Puffs.packSigned(0f, 1f, 0f, 0.15f), Puffs.pack(0f, 0f, 0f, fire.row()), Puffs.pack(sky, lamp, 0.45f, 0f));
            }
        }
    }

    /** La couronne de poussiere : elle suit le relief, vite d'abord, puis elle retombe. */
    private void drawDust(Frame frame, float t, float ox, float oy, float oz, float detail, float hot) {
        float[] c = tone();
        int count = Math.max(8, Math.round(dusts.length / DUST * Math.min(detail, 1f)));
        for (int k = 0; k < Math.min(count, dusts.length / DUST); k++) {
            int i = k * DUST;
            float end = 2.6f * pace * dusts[i + 5];
            if (t > end) {
                continue;
            }
            float out = radius * (0.35f + 2.35f * dusts[i + 1] * Curves.drag(t, 2.3f / pace));
            float size = radius * (0.14f + 0.24f * Curves.drag(t, 1.7f / pace)) * dusts[i + 2];
            float px = Curves.cos(dusts[i]) * out;
            float pz = Curves.sin(dusts[i]) * out;
            float py = ground.height(dusts[i], out) - (float) y + size * (0.30f + 0.35f * Curves.drag(t, 0.8f / pace));
            float fade = Curves.unit(t / 0.06f) * (1f - Curves.smooth(end * 0.15f, end, t)) * 0.50f;
            float warm = hot * Curves.unit(1.6f - out / radius) * 0.35f;
            frame.puffs.add(ox + px, oy + py, oz + pz, size, dusts[i + 4] - t * 0.5f, dusts[i + 3], 0.24f + 0.56f * Curves.unit(t / end), 0f,
                    Puffs.pack(ground.r, ground.g, ground.b, fade),
                    Puffs.packSigned(Curves.cos(dusts[i]) * 0.55f, 0.8f, Curves.sin(dusts[i]) * 0.55f, 0.35f),
                    Puffs.pack(c[0] * warm, c[1] * warm, c[2] * warm, fire.row()),
                    Puffs.pack(sky, lamp, 0.55f, 0f));
        }
    }

    /** La fumee du cratere, qui monte encore quand le reste s'est dissipe. */
    private void drawColumn(Frame frame, float t, float ox, float oy, float oz, float detail) {
        if (wet) {
            return;
        }
        int count = Math.min(columns.length / COLUMN, Math.max(6, Math.round(columns.length / COLUMN * Math.min(detail, 1f))));
        float feed = life * 0.40f;
        for (int k = 0; k < count; k++) {
            int i = k * COLUMN;
            float born = 0.25f * pace + columns[i] * feed;
            float since = t - born;
            float last = life * 0.72f;
            if (since < 0f || since > last) {
                continue;
            }
            float old = since / last;
            float rise = radius * (0.06f + 1.9f * (float) Math.pow(old, 0.85));
            float spread = radius * (0.20f + 0.34f * old);
            float px = columns[i + 1] * spread + windX * since * (0.8f + old * 1.3f);
            float pz = columns[i + 2] * spread + windZ * since * (0.8f + old * 1.3f);
            float size = radius * (0.20f + 0.30f * (float) Math.sqrt(old)) * columns[i + 3];
            float weak = 1f - 0.45f * columns[i];
            float fade = Curves.unit(since / 0.25f) * (1f - Curves.smooth(0.35f, 1f, old)) * 0.78f * weak * smoke;
            float heat = Curves.unit(1f - since / (0.7f * pace)) * 0.42f * Curves.unit(1.1f - columns[i] * 1.6f);
            float tone = Curves.mix(0.10f, 0.33f, old);
            frame.puffs.add(ox + px, oy + (ground.floor - (float) y) + rise, oz + pz, size, columns[i + 5] + since * 0.22f, columns[i + 4],
                    0.10f + 0.62f * old, heat, Puffs.pack(tone * 1.02f, tone, tone * 0.97f, fade),
                    Puffs.packSigned(columns[i + 1] * 0.6f, 0.75f, columns[i + 2] * 0.6f, 0.25f),
                    Puffs.pack(0f, 0f, 0f, fire.row()), Puffs.pack(sky, lamp, 0.45f, 0f));
        }
    }

    private void drawSparks(Frame frame, float t, float ox, float oy, float oz, float detail) {
        int count = Math.round(sparks.length / SPARK * Math.min(detail, 1f));
        float push = 4.4f * radius / pace;
        float brake = 2.1f / pace;
        float pull = 9f;
        for (int k = 0; k < count; k++) {
            int i = k * SPARK;
            float end = (0.45f + 1.15f * sparks[i + 4]) * (0.55f + 0.45f * pace);
            if (t > end) {
                continue;
            }
            float speed = push * sparks[i + 3];
            float went = speed * Curves.drag(t, brake) / brake;
            float now = speed * (float) Math.exp(-brake * t);
            float px = sparks[i] * went;
            float py = sparks[i + 1] * went - 0.5f * pull * t * t;
            float pz = sparks[i + 2] * went;
            if (ground.near() && py + y < ground.floor) {
                continue;
            }
            float vx = sparks[i] * now;
            float vy = sparks[i + 1] * now - pull * t;
            float vz = sparks[i + 2] * now;
            float v = (float) Math.sqrt(vx * vx + vy * vy + vz * vz) + 0.001f;
            float thin = 0.020f + 0.006f * (float) Math.sqrt(radius);
            float left = 1f - t / end;
            float blink = 0.75f + 0.25f * Curves.sin(t * 60f + sparks[i + 5] * 40f);
            frame.sparks.add(ox + px, oy + py, oz + pz, thin, Curves.clamp(v * 0.034f / thin, 2f, 60f), sparks[i + 5], 0f, 0.35f + 0.6f * left,
                    Puffs.pack(1f, 1f, 1f, Curves.unit(left * 2.5f) * blink), Puffs.packSigned(vx / v, vy / v, vz / v, 0f),
                    Puffs.pack(0f, 0f, 0f, fire.row()), Puffs.pack(1f, 1f, 0f, Puffs.STREAK / 255f));
        }
    }
}
