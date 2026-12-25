package fr.atraxterra.ondedechoc.render;

import fr.atraxterra.ondedechoc.engine.Curves;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;

/** D'ou vient la lumiere : le soleil, la lune, ou nulle part sous terre et dans le Nether. */
final class Sky {

    private static final Sky NOW = new Sky();

    float dirX;
    float dirY;
    float dirZ;
    /** 1 en plein jour, 0 la nuit. */
    float day;
    float sunR;
    float sunG;
    float sunB;
    float skyR;
    float skyG;
    float skyB;
    float groundR;
    float groundG;
    float groundB;

    static Sky of(LevelRenderState state) {
        SkyRenderState sky = state.skyRenderState;
        NOW.read(sky);
        return NOW;
    }

    private void read(SkyRenderState sky) {
        if (sky.skybox != DimensionType.Skybox.OVERWORLD) {
            // pas d'astre : une lumiere egale, un peu plus forte d'en haut
            dirX = 0.3f;
            dirY = 0.9f;
            dirZ = 0.3f;
            day = 0.35f;
            sun(0.16f, 0.15f, 0.15f);
            sky(0.72f, 0.70f, 0.72f);
            ground(0.50f, 0.46f, 0.44f);
            return;
        }
        float height = Curves.cos(sky.sunAngle);
        day = Curves.smooth(-0.12f, 0.22f, height);
        float clear = Curves.mix(0.25f, 1f, sky.rainBrightness);
        if (height > -0.06f) {
            aim(sky.sunAngle);
            float low = 1f - Curves.smooth(0.02f, 0.42f, height);
            float force = Curves.smooth(-0.06f, 0.10f, height) * clear;
            sun(force * Curves.mix(0.92f, 1.25f, low), force * Curves.mix(0.88f, 0.62f, low), force * Curves.mix(0.80f, 0.28f, low));
        } else {
            aim(sky.moonAngle);
            // la table de lumiere du jeu assombrit deja la nuit : ici, seulement l'equilibre entre lune et ciel
            float force = 0.85f * Curves.smooth(0f, 0.3f, Curves.cos(sky.moonAngle)) * clear;
            sun(force * 0.80f, force * 0.88f, force);
        }
        float gray = 1f - clear * 0.6f;
        sky(Curves.mix(0.70f, 0.74f, gray), Curves.mix(0.76f, 0.74f, gray), Curves.mix(0.88f, 0.76f, gray));
        ground(0.42f, 0.39f, 0.35f);
    }

    /** L'astre tourne d'est en ouest autour de l'axe nord-sud ; a zero, il est au zenith. */
    private void aim(float angle) {
        dirX = -Curves.sin(angle);
        dirY = Curves.cos(angle);
        dirZ = 0.12f;
        float length = (float) Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        dirX /= length;
        dirY /= length;
        dirZ /= length;
    }

    private void sun(float r, float g, float b) {
        sunR = r;
        sunG = g;
        sunB = b;
    }

    private void sky(float r, float g, float b) {
        skyR = r;
        skyG = g;
        skyB = b;
    }

    private void ground(float r, float g, float b) {
        groundR = r;
        groundG = g;
        groundB = b;
    }
}
