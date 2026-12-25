package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.Settings;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

/**
 * Une explosion ordinaire, d'une grenade a un missile : un eclair en etoile pendant deux
 * images, une boule de feu qui prend sa taille d'un coup, puis la fumee qui la mange par
 * les bords, monte et se dechire.
 */
public final class Blast extends Effect {

    /** Le temps que dure l'etoile. */
    private static final float FLASH = 0.10f;

    /** Une bouffee de la boule de feu. */
    private record Ball(float dx, float dy, float dz, float size, float speed, int drawing, float cool, float end, float sway, float drift) {
    }

    /** Une bouffee de la couronne de poussiere. */
    private record Dust(float angle, float out, float size, int drawing, float end) {
    }

    /** Un eclat, dont on ne voit que la trainee. */
    private record Jet(float dx, float dy, float dz, float speed, int drawing) {
    }

    private record Ember(float dx, float dy, float dz, float speed, float end) {
    }

    private final float radius;
    /** L'echelle de temps : une grosse explosion se deploie plus lentement. */
    private final float pace;
    private final float life;
    private final Fire fire;
    /** Presque sans fumee : ce qui brule n'est pas du carburant. */
    private final boolean clean;
    private final Ground ground;
    /** Sous l'eau : pas de feu, une gerbe. */
    private final boolean wet;
    private final int seed;
    private final float windX;
    private final float windZ;
    private final List<Ball> balls = new ArrayList<>();
    private final List<Dust> dusts = new ArrayList<>();
    private final List<Jet> jets = new ArrayList<>();
    private final List<Ember> embers = new ArrayList<>();
    private float sky = 1f;
    private float lamp;

    private Blast(ClientLevel level, double x, double y, double z, float radius, Fire fire, boolean clean) {
        super(level, x, y, z);
        this.radius = radius;
        this.pace = (float) Math.sqrt(radius / 5f);
        this.life = 3.6f * pace * Settings.share(Settings.LINGER);
        this.fire = fire;
        this.clean = clean;
        this.ground = new Ground(level, x, y, z, radius * 1.3f + 1f, radius * 3f, radius > 7f ? 48 : 24, radius > 7f ? 16 : 10);
        this.wet = ground.drowned;
        Rng rng = new Rng(Double.doubleToLongBits(x * 31 + y) ^ Double.doubleToLongBits(z) ^ level.getGameTime());
        this.seed = rng.below(200);
        float to = (level.getGameTime() / 24000f + 0.7f) * 6.28f;
        this.windX = Curves.cos(to) * 0.10f;
        this.windZ = Curves.sin(to) * 0.10f;

        // trois tailles : quelques masses, des bosses, et des petites qui decoupent le contour
        balls(rng, 6, 0.46f, 0.58f, 0.15f, 0.55f);
        balls(rng, 12, 0.28f, 0.40f, 0.60f, 1.00f);
        balls(rng, 14, 0.13f, 0.22f, 0.95f, 1.35f);
        if (ground.near()) {
            int count = 34;
            for (int i = 0; i < count; i++) {
                dusts.add(new Dust((i / (float) count * 2f + rng.signed() * 0.02f) * 6.2832f, rng.unit() < 0.7f ? rng.range(0.74f, 1f) : rng.range(0.40f, 0.74f),
                        rng.range(0.13f, 0.27f), rng.below(32), rng.range(0.6f, 1f)));
            }
        }
        int count = clean ? 0 : 5 + Math.min(5, (int) (radius / 5f));
        for (int i = 0; i < count; i++) {
            float angle = i / (float) count * 6.2832f + rng.signed() * 0.3f;
            float rise = ground.near() ? rng.range(0.5f, 1.25f) : rng.range(-0.9f, 1.3f);
            jets.add(new Jet(Curves.cos(angle) * Curves.cos(rise), Curves.sin(rise), Curves.sin(angle) * Curves.cos(rise), rng.range(0.7f, 1.15f), rng.below(32)));
        }
        if (wet) {
            // une gerbe est faite de paquets d'eau, plus nombreux et plus petits
            balls(rng, 26, 0.10f, 0.20f, 0.60f, 1.35f);
        }
        for (int i = 0; i < 44; i++) {
            float up = ground.near() ? rng.range(0.1f, 1f) : rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            embers.add(new Ember(Curves.cos(angle) * flat, up, Curves.sin(angle) * flat, rng.range(0.4f, 1.3f), rng.range(0.4f, 1f)));
        }
        readLight();
    }

    private void balls(Rng rng, int count, float least, float most, float slow, float fast) {
        for (int i = 0; i < count; i++) {
            float up = ground.near() ? (float) Math.pow(rng.unit(), 0.8) : rng.signed();
            float flat = (float) Math.sqrt(1f - up * up);
            float angle = rng.angle();
            balls.add(new Ball(Curves.cos(angle) * flat, up, Curves.sin(angle) * flat, rng.range(least, most), rng.range(slow, fast), rng.below(32),
                    rng.range(0.75f, 1.3f), rng.range(0.72f, 1f), rng.signed(), rng.signed()));
        }
    }

    /** @param radius le rayon de la boule de feu, en blocs */
    public static void start(ClientLevel level, double x, double y, double z, float radius, Fire fire) {
        launch(new Blast(level, x, y, z, Curves.clamp(radius, 1.2f, 45f), fire, false));
    }

    /** Sans trainees ni fumee noire. */
    public static void clean(ClientLevel level, double x, double y, double z, float radius, Fire fire) {
        launch(new Blast(level, x, y, z, Curves.clamp(radius, 1.2f, 45f), fire, true));
    }

    private static void launch(Blast blast) {
        Engine.add(blast);
        blast.throwBlocks();
        float size = blast.radius;
        Shake.from(blast.x, blast.y, blast.z, Curves.unit(0.35f + size * 0.030f), 14f + size * 7f, 0.35f + size * 0.05f);
        if (size > 10f) {
            Glare.from(blast.x, blast.y, blast.z, Curves.unit(size * 0.014f), size * 6f, 0.2f + size * 0.01f, 0xFFF1D8);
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
        return age / 20f > life + 0.5f;
    }

    @Override
    public void draw(Frame frame, float t) {
        if (!wet) {
            float glow = 2.6f * Curves.pulse(t, 0.02f, 0.07f + 0.03f * pace) + 1.5f * Curves.pulse(t, 0.05f, 0.40f * pace);
            frame.light(x, y + radius * 0.5f, z, 7f + radius * 6.5f, fire, glow);
        }
        if (frame.behind(x, y, z, radius * 5f)) {
            return;
        }
        // son propre feu eclaire sa fumee et sa poussiere, comme une torche
        float torch = wet ? lamp : Math.max(lamp, Curves.unit(1.3f - 0.8f * t / pace));
        Brush brush = frame.brush(x, y, z, radius / 24f, fire, sky, torch);
        if (t < FLASH && !wet) {
            // une seule etoile d'abord, sans rien autour ; puis la meme, plus grande, sur la boule qui nait
            brush.star(0f, radius * 0.3f, 0f, radius * (t < FLASH / 2 ? 1.35f : 1.65f), 0.42f, 11, seed);
            if (t < FLASH / 2) {
                return;
            }
        }
        float now = Frame.beat(t);
        drawDust(frame, brush, t, now);
        if (wet) {
            drawSplash(brush, t, now);
            return;
        }
        drawBall(frame, brush, t, now);
        drawJets(frame, brush, t);
        drawEmbers(frame, brush, t);
    }

    private void drawBall(Frame frame, Brush brush, float t, float now) {
        for (int i = 0; i < balls.size() * frame.share; i++) {
            Ball ball = balls.get(i);
            float end = clean ? life * 0.45f * ball.end : life * ball.end;
            if (t > end) {
                continue;
            }
            float slow = Curves.drag(t, 1f / pace);
            float out = radius * (0.12f + 0.66f * ball.speed * Curves.drag(t, 13f / pace) + 0.42f * ball.speed * Curves.drag(t - 0.2f * pace, 0.9f / pace));
            float lift = radius * (0.55f + 1.25f * Math.max(ball.dy, 0.25f) * ball.end) * Curves.drag(t - 0.10f * pace, 0.62f / pace);
            float px = ball.dx * out + radius * slow * (ball.sway * 0.10f + windX * t / pace);
            float py = ball.dy * out + lift;
            float pz = ball.dz * out + radius * slow * (ball.drift * 0.10f + windZ * t / pace);
            float size = radius * ball.size * (0.55f + 0.55f * Curves.drag(t, 14f / pace) + 0.22f * Curves.drag(t - 0.2f * pace, 0.8f / pace));
            float heat = Curves.unit(1.10f - now / (pace * 0.66f * ball.cool) * (ball.speed > 0.95f ? 1.25f : 1f));
            float under = ball.dy < 0.6f ? Math.max(0f, 0.86f - 0.62f * t / pace) : 0f;
            int base = 2 + (int) (2.99f * Curves.smooth(0.45f * pace, life * 0.62f, now));
            brush.puff(px, py, pz, size, ball.drawing, torn(now / end, 0.40f), heat, under, Brush.SMOKE, base,
                    px, py - lift - radius * 0.35f, pz, 0.45f);
        }
    }

    /** Une bouffee reste entiere jusqu'a {@code from} de sa vie, puis se troue. */
    private static float torn(float old, float from) {
        return old <= from ? 0f : (float) Math.pow((old - from) / (1f - from), 0.85);
    }

    /** Les trainees des eclats : des bouffees de plus en plus petites, semees le long de la chute. */
    private void drawJets(Frame frame, Brush brush, float t) {
        int links = 13;
        for (int j = 0; j < jets.size() * frame.share; j++) {
            Jet jet = jets.get(j);
            for (int k = 0; k < links; k++) {
                float along = (k + 0.5f) / links;
                float left = along * 0.75f * pace;
                float since = t - left;
                float last = 0.75f * pace * (1.15f - along * 0.5f);
                if (since < 0f || since > last) {
                    continue;
                }
                float went = radius * 2.6f * jet.speed * Curves.drag(left, 1.7f / pace);
                float px = jet.dx * went;
                float py = jet.dy * went - radius * 1.15f * (left / pace) * (left / pace);
                float pz = jet.dz * went;
                if (ground.near() && py + y < ground.floor) {
                    continue;
                }
                float old = since / last;
                brush.puff(px, py, pz, radius * (0.115f - 0.055f * along) * (1f + 0.5f * Curves.drag(since, 4f)), (jet.drawing + k * 5) % 32,
                        torn(old, 0.25f), Math.max(0f, 0.62f - since * 3.6f / pace), 0f, Brush.SMOKE, 2 + (int) (old * 2f), px, py, pz, 0.2f);
            }
        }
    }

    /** La couronne de poussiere : elle suit le relief, vite d'abord, puis retombe en lambeaux. */
    private void drawDust(Frame frame, Brush brush, float t, float now) {
        for (int i = 0; i < dusts.size() * frame.share; i++) {
            Dust dust = dusts.get(i);
            float end = 1.7f * pace * dust.end;
            if (t > end) {
                continue;
            }
            float out = radius * (0.45f + 1.95f * dust.out * Curves.drag(t, 3.6f / pace));
            float size = radius * dust.size * (0.55f + 0.6f * Curves.drag(t, 4f / pace));
            float cos = Curves.cos(dust.angle);
            float sin = Curves.sin(dust.angle);
            float py = ground.height(dust.angle, out) - (float) y + size * 0.55f;
            brush.dust(cos * out, py, sin * out, size, dust.drawing, torn(now / end, 0.30f), Math.max(0f, 0.7f - 2.4f * t / pace), ground, cos, 0.3f, sin, 0.16f);
        }
    }

    /** La gerbe d'eau : elle jaillit, s'arrete, et retombe sur elle-meme. */
    private void drawSplash(Brush brush, float t, float now) {
        for (Ball ball : balls) {
            float end = 1.9f * pace * ball.end;
            if (t > end) {
                continue;
            }
            float out = radius * 0.62f * ball.speed * Curves.drag(t, 5f / pace);
            float py = radius * (1f + 1.9f * ball.dy * ball.speed) * Curves.drag(t, 4.5f / pace) - 3.4f * t * t;
            brush.puff(ball.dx * out, py, ball.dz * out, radius * ball.size * (0.4f + 0.35f * Curves.drag(t, 6f / pace)), ball.drawing,
                    torn(now / end, 0.35f), 0f, 0f, Brush.SPRAY, 2, ball.dx, ball.dy, ball.dz, 0.2f);
        }
        for (Ember drop : embers) {
            float py = drop.dy * radius * 3.4f * drop.speed * Curves.drag(t, 2.2f / pace) - 4.6f * t * t;
            float went = radius * 1.3f * drop.speed * Curves.drag(t, 2.2f / pace);
            if (t < 2.2f * pace * drop.end) {
                brush.drop(drop.dx * went, py, drop.dz * went, drop.end > 0.7f ? 2 : 1, drop.end > 0.85f ? 6 : 4);
            }
        }
    }

    private void drawEmbers(Frame frame, Brush brush, float t) {
        for (int i = 0; i < embers.size() * frame.share; i++) {
            Ember ember = embers.get(i);
            float end = (0.35f + 0.75f * ember.end) * (0.6f + 0.4f * pace);
            if (t > end) {
                continue;
            }
            float went = radius * 2.4f * ember.speed * Curves.drag(t, 2f / pace);
            float py = ember.dy * went - 4.6f * t * t;
            if (ground.near() && py + y < ground.floor) {
                continue;
            }
            float left = 1f - t / end;
            brush.ember(ember.dx * went, py, ember.dz * went, left > 0.55f ? 2 : 1, 0.25f + 0.7f * left);
        }
    }
}
