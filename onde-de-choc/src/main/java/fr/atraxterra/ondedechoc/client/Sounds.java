package fr.atraxterra.ondedechoc.client;

import fr.atraxterra.ondedechoc.OndeDeChoc;
import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.engine.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/**
 * Les sons de l'addon s'ajoutent a ceux de NTM : le coup dans la poitrine, l'echo, le
 * grondement. Ils arrivent apres l'image, le temps que le son parcoure la distance.
 *
 * <p>Ils ne passent pas par les registres : le serveur n'a pas a les connaitre.
 */
public final class Sounds {

    /** Le pas de NTM : la moitie de la vitesse reelle du son, pour que le retard s'entende. */
    private static final float BLOCKS_PER_TICK = 8.6f;

    private Sounds() {
    }

    public static boolean on() {
        return Settings.on(Settings.SOUNDS);
    }

    /** Une explosion ordinaire, entendue de pres ou de loin selon sa taille. */
    public static void blast(double x, double y, double z, float radius) {
        float dist = distance(x, y, z);
        float reach = 40f + radius * 16f;
        if (!on() || dist > reach) {
            return;
        }
        float near = 16f + radius * 4.5f;
        float loud = Curves.unit(0.35f + radius * 0.05f);
        float left = 1f - dist / reach;
        float pitch = Curves.clamp(1.25f - radius * 0.022f, 0.62f, 1.2f);
        int delay = (int) (dist / BLOCKS_PER_TICK);
        float close = 1f - Curves.smooth(near * 0.7f, near * 1.5f, dist);
        if (close > 0.02f) {
            play("proche", SoundSource.BLOCKS, loud * close, pitch, delay, x, y, z);
        }
        if (close < 0.98f) {
            play("loin", SoundSource.BLOCKS, loud * (1f - close) * (float) Math.sqrt(left), pitch, delay, x, y, z);
        }
    }

    /** L'onde d'une bombe nucleaire vient d'arriver ; {@code left} : 1 au point zero, 0 a la limite. */
    public static void nuke(double x, double y, double z, float unit, float left) {
        float loud = Curves.unit(0.25f + 0.85f * left) * Curves.unit(0.45f + unit * 0.7f);
        play("souffle", SoundSource.HOSTILE, loud, Curves.clamp(1.12f - unit * 0.12f, 0.7f, 1.25f), 0, x, y, z);
        play("grondement", SoundSource.HOSTILE, loud * 0.85f, Curves.clamp(1.05f - unit * 0.08f, 0.75f, 1.2f), 6, x, y, z);
    }

    public static void charge(double x, double y, double z, float radius, float seconds) {
        single("charge", x, y, z, radius, Curves.clamp(2.6f / Math.max(seconds, 0.3f), 0.5f, 2f));
    }

    public static void discharge(double x, double y, double z, float radius) {
        single("decharge", x, y, z, radius, Curves.clamp(1.2f - radius * 0.006f, 0.6f, 1.25f));
    }

    private static void single(String name, double x, double y, double z, float radius, float pitch) {
        float dist = distance(x, y, z);
        float reach = 60f + radius * 9f;
        if (on() && dist < reach) {
            float left = 1f - dist / reach;
            play(name, SoundSource.HOSTILE, Curves.unit(0.45f + radius * 0.02f) * (float) Math.sqrt(left), pitch, (int) (dist / BLOCKS_PER_TICK), x, y, z);
        }
    }

    private static float distance(double x, double y, double z) {
        Minecraft game = Minecraft.getInstance();
        return game.player == null ? Float.MAX_VALUE : (float) Math.sqrt(game.player.distanceToSqr(x, y, z));
    }

    private static void play(String name, SoundSource source, float volume, float pitch, int delay, double x, double y, double z) {
        if (volume <= 0.01f) {
            return;
        }
        RandomSource random = SoundInstance.createUnseededRandom();
        Identifier id = OndeDeChoc.id(name);
        // la distance est deja comptee dans le volume : le moteur ne garde que la direction
        SimpleSoundInstance sound = new SimpleSoundInstance(id, source, volume, pitch * (0.96f + random.nextFloat() * 0.08f), random,
                false, 0, SoundInstance.Attenuation.NONE, x, y, z, false);
        if (delay <= 0) {
            Minecraft.getInstance().getSoundManager().play(sound);
        } else {
            Minecraft.getInstance().getSoundManager().playDelayed(sound, delay);
        }
    }
}
