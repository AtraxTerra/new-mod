package fr.atraxterra.ondedechoc.client;

import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.engine.Curves;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Les secousses de la camera : elles s'ajoutent sans jamais depasser quelques degres. */
public final class Shake {

    /** L'elan restant, de 0 a 1 ; la secousse en suit le carre, pour finir en douceur. */
    private static float force;
    private static float before;
    private static float fade = 0.05f;
    private static int ticks;

    private Shake() {
    }

    /** @param strength de 0 a 1 ; @param seconds la duree */
    public static void add(float strength, float seconds) {
        if (strength <= 0.01f) {
            return;
        }
        float wanted = Curves.unit(strength);
        if (wanted > force) {
            force = wanted;
            fade = 1f / Math.max(4f, seconds * 20f) * wanted;
        }
    }

    /** Une explosion a cette distance : pleine a bout portant, nulle au-dela de sa portee. */
    public static void from(double x, double y, double z, float strength, float reach, float seconds) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null) {
            return;
        }
        float near = 1f - (float) Math.sqrt(game.player.distanceToSqr(x, y, z)) / reach;
        if (near > 0f) {
            add(strength * near * (0.4f + 0.6f * near), seconds);
        }
    }

    public static void tick() {
        before = force;
        force = Math.max(0f, force - fade);
        ticks++;
    }

    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        float share = Settings.share(Settings.SHAKE);
        if (force <= 0f && before <= 0f || share <= 0f) {
            return;
        }
        float partial = (float) event.getPartialTick();
        float now = Curves.mix(before, force, partial);
        float size = now * now * 3.2f * share;
        float t = (ticks + partial) * 0.05f;
        event.setYaw(event.getYaw() + size * wobble(t, 0f));
        event.setPitch(event.getPitch() + size * wobble(t, 11.3f) * 0.8f);
        event.setRoll(event.getRoll() + size * wobble(t, 23.9f) * 0.9f);
    }

    private static float wobble(float t, float phase) {
        return Curves.sin(t * 41f + phase) * 0.5f + Curves.sin(t * 67f + phase * 2.7f) * 0.32f + Curves.sin(t * 19f + phase * 1.9f) * 0.4f;
    }
}
