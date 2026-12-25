package fr.atraxterra.ondedechoc.client;

import fr.atraxterra.ondedechoc.OndeDeChoc;
import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.engine.Curves;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** L'eblouissement : l'ecran blanchit, puis la vue revient. Plus faible de dos, ou a l'abri. */
public final class Glare {

    private static float force;
    private static float seconds;
    private static int color = 0xFFFFFF;
    private static long since;

    private Glare() {
    }

    public static void register(RegisterGuiLayersEvent event) {
        event.registerBelowAll(OndeDeChoc.id("eblouissement"), Glare::draw);
    }

    /** @param strength la part de blanc d'un regard en face, sans obstacle ; @param reach la distance ou il ne reste rien */
    public static void from(double x, double y, double z, float strength, float reach, float duration, int rgb) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.level == null) {
            return;
        }
        Vec3 eye = game.player.getEyePosition();
        Vec3 way = new Vec3(x, y, z).subtract(eye);
        double dist = way.length();
        float near = 1f - (float) dist / reach;
        if (near <= 0f) {
            return;
        }
        float facing = dist < 1 ? 1f : (float) way.normalize().dot(game.player.getLookAngle());
        float seen = Curves.mix(0.35f, 1f, Curves.smooth(-0.2f, 0.75f, facing));
        HitResult hit = game.level.clip(new ClipContext(eye, new Vec3(x, y, z), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, game.player));
        if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceTo(eye) < dist * 0.9 - 6) {
            seen *= 0.45f;
        }
        float wanted = strength * seen * (float) Math.sqrt(near);
        if (wanted > left()) {
            force = Math.min(1f, wanted);
            seconds = duration;
            color = rgb;
            since = System.nanoTime();
        }
    }

    private static float left() {
        if (force <= 0f) {
            return 0f;
        }
        float t = (System.nanoTime() - since) * 1e-9f / Math.max(seconds, 0.05f);
        return t >= 1f ? 0f : force * (1f - t) * (1f - t);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        float now = left() * Settings.share(Settings.GLARE);
        if (now > 0.004f) {
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), Math.round(Curves.unit(now) * 255f) << 24 | color);
        }
    }
}
