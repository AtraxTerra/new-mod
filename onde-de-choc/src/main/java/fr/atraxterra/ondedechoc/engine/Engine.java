package fr.atraxterra.ondedechoc.engine;

import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Les explosions en cours chez le joueur. */
public final class Engine {

    /** Au-dela, une salve d'artillerie finirait par peser : la plus vieille cede. */
    private static final int MOST = 64;

    private static final List<Effect> EFFECTS = new ArrayList<>();
    private static ClientLevel world;

    private Engine() {
    }

    public static void add(Effect effect) {
        if (EFFECTS.size() >= MOST) {
            EFFECTS.removeFirst();
        }
        EFFECTS.add(effect);
    }

    public static void tick(ClientLevel level) {
        if (level != world) {
            EFFECTS.clear();
            world = level;
        }
        for (int i = EFFECTS.size() - 1; i >= 0; i--) {
            Effect effect = EFFECTS.get(i);
            effect.tick();
            if (effect.done()) {
                EFFECTS.remove(i);
            }
        }
    }

    /** L'effet de ce genre deja en cours a cet endroit. */
    public static <T extends Effect> @Nullable T find(Class<T> kind, ClientLevel level, double x, double y, double z, double within) {
        for (Effect effect : EFFECTS) {
            double dx = effect.x - x;
            double dy = effect.y - y;
            double dz = effect.z - z;
            if (kind.isInstance(effect) && effect.level == level && dx * dx + dy * dy + dz * dz < within * within) {
                return kind.cast(effect);
            }
        }
        return null;
    }

    public static void clear() {
        EFFECTS.clear();
        world = null;
    }

    public static boolean idle() {
        return EFFECTS.isEmpty();
    }

    public static int count() {
        return EFFECTS.size();
    }

    public static void draw(Frame frame, float partial) {
        for (int i = 0; i < EFFECTS.size(); i++) {
            Effect effect = EFFECTS.get(i);
            effect.draw(frame, effect.seconds(partial));
        }
    }
}
