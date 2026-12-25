package fr.atraxterra.ondedechoc.render;

import fr.atraxterra.ondedechoc.engine.Curves;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector3f;

/** D'ou vient la lumiere : le soleil, la lune, ou d'en haut quand il n'y a pas d'astre. */
final class Sky {

    final Vector3f toward = new Vector3f();
    /** 1 en plein jour, 0 la nuit. */
    float day;

    void read(SkyRenderState sky, Vector3f ahead) {
        if (sky.skybox != DimensionType.Skybox.OVERWORLD) {
            toward.set(0.3f, 0.9f, 0.3f);
            day = 0f;
        } else {
            float height = Curves.cos(sky.sunAngle);
            float angle = height > -0.06f ? sky.sunAngle : sky.moonAngle;
            // l'astre tourne d'est en ouest autour de l'axe nord-sud ; a zero, il est au zenith
            toward.set(-Curves.sin(angle), Curves.cos(angle), 0.12f);
            day = Curves.smooth(-0.12f, 0.22f, height);
        }
        // un peu d'en haut et un peu de face : meme a contre-jour, un nuage garde du volume
        toward.normalize().add(0f, 0.55f, 0f).sub(ahead.x * 0.35f, ahead.y * 0.35f, ahead.z * 0.35f).normalize();
    }
}
