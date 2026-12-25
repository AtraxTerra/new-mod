package fr.atraxterra.ondedechoc.fx;

import fr.atraxterra.ondedechoc.render.Fire;
import net.minecraft.client.multiplayer.ClientLevel;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Les effets que la commande d'essai sait montrer. */
public enum Preview {
    GRENADE(18, (level, x, y, z, s) -> Blast.start(level, x, y, z, 3f * s, Fire.PLAIN)),
    CHARGE(40, (level, x, y, z, s) -> Blast.start(level, x, y, z, 7f * s, Fire.PLAIN)),
    OBUS(60, (level, x, y, z, s) -> Blast.start(level, x, y, z, 11f * s, Fire.PLAIN)),
    MISSILE(90, (level, x, y, z, s) -> Blast.start(level, x, y, z, 20f * s, Fire.PLAIN)),
    OGIVE(90, (level, x, y, z, s) -> Mushroom.start(level, x, y, z, 0.12f * s, Fire.PLAIN, 0)),
    NUCLEAIRE(300, (level, x, y, z, s) -> Mushroom.start(level, x, y, z, s, Fire.PLAIN, 0)),
    BALEFIRE(300, (level, x, y, z, s) -> Mushroom.start(level, x, y, z, s, Fire.BALE, 0)),
    DIGAMMA(300, (level, x, y, z, s) -> Mushroom.start(level, x, y, z, s, Fire.DIGAMMA, 0)),
    FROID(300, (level, x, y, z, s) -> Mushroom.start(level, x, y, z, s, Fire.COLD, 0)),
    ANTIMATIERE(300, (level, x, y, z, s) -> Mushroom.start(level, x, y, z, s, Fire.AMAT, 0)),
    ECLAT(50, (level, x, y, z, s) -> Burst.start(level, x, y, z, 10f * s, Fire.AMAT)),
    SCHRABIDIUM(120, (level, x, y, z, s) -> Orb.start(level, x, y + 1, z, 32f * s, 1.1f, 0.22f, Fire.SCHRAB, false, 0)),
    SOLINIUM(120, (level, x, y, z, s) -> Orb.start(level, x, y + 1, z, 32f * s, 1.8f, 0.22f, Fire.SPARK, false, 0)),
    ARCENCIEL(120, (level, x, y, z, s) -> Orb.start(level, x, y + 1, z, 32f * s, 1.8f, 0.22f, Fire.AMAT, true, 0)),
    IEM(120, (level, x, y, z, s) -> {
        int[] age = new int[1];
        Orb.follow(level, x, y + 1, z, 50f * s, 2.5f, Fire.SPARK, false, true, () -> ++age[0] > 50 * s ? -1f : age[0]);
    });

    private static final List<String> NAMES = Arrays.stream(values()).map(p -> p.name().toLowerCase(Locale.ROOT)).toList();

    /** A combien de blocs le montrer quand le joueur ne vise rien. */
    public final int distance;
    private final Starter starter;

    Preview(int distance, Starter starter) {
        this.distance = distance;
        this.starter = starter;
    }

    public static List<String> names() {
        return NAMES;
    }

    public static Preview named(String name) {
        int at = NAMES.indexOf(name.toLowerCase(Locale.ROOT));
        return at < 0 ? null : values()[at];
    }

    public void start(ClientLevel level, double x, double y, double z, float size) {
        starter.start(level, x, y, z, size);
    }

    @FunctionalInterface
    private interface Starter {
        void start(ClientLevel level, double x, double y, double z, float size);
    }
}
