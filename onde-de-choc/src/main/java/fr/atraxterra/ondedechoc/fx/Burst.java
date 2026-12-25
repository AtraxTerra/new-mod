package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.engine.Curves;
import fr.atraxterra.ondedechoc.render.Fire;
import net.minecraft.client.multiplayer.ClientLevel;

/** Une charge d'antimatiere : la sphere claque en un clin d'oeil, et souffle le sol autour d'elle. */
public final class Burst {

    private Burst() {
    }

    public static void start(ClientLevel level, double x, double y, double z, float radius, Fire fire) {
        float size = Curves.clamp(radius, 1.5f, 40f);
        Orb.start(level, x, y, z, size * 0.95f, 0.16f + size * 0.006f, 0.08f, fire, false, 0);
        Blast.clean(level, x, y, z, size * 0.8f, fire);
    }
}
