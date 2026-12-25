package fr.atraxterra.ondedechoc;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Les reglages du joueur : fichier config/ondedechoc-client.toml, ou l'ecran des mods. */
public final class Settings {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue BLASTS;
    public static final ModConfigSpec.BooleanValue NUKES;
    public static final ModConfigSpec.BooleanValue ENERGY;
    public static final ModConfigSpec.BooleanValue VANILLA;
    public static final ModConfigSpec.BooleanValue LIGHT;
    public static final ModConfigSpec.BooleanValue SMALL;
    public static final ModConfigSpec.IntValue GLARE;
    public static final ModConfigSpec.IntValue SHAKE;
    public static final ModConfigSpec.IntValue LINGER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        BLASTS = builder.comment("Refaire les explosions ordinaires de NTM : charges, obus, missiles.")
                .translation("ondedechoc.configuration.explosions").define("explosions", true);
        NUKES = builder.comment("Refaire les explosions nucleaires de NTM (et de Leafia).")
                .translation("ondedechoc.configuration.nucleaire").define("nucleaire", true);
        ENERGY = builder.comment("Refaire les explosions d'energie : antimatiere, schrabidium, solinium, IEM.")
                .translation("ondedechoc.configuration.energie").define("energie", true);
        VANILLA = builder.comment("Refaire aussi les explosions du jeu : TNT, creepers, lits.")
                .translation("ondedechoc.configuration.jeu").define("jeu", true);
        LIGHT = builder.comment("Les explosions eclairent le decor.")
                .translation("ondedechoc.configuration.lumiere").define("lumiere", true);
        SMALL = builder.comment("Films en demi-definition : moins nets, mais quatre fois moins de memoire video. Prend effet en rejoignant un monde.")
                .translation("ondedechoc.configuration.leger").define("leger", false);
        GLARE = builder.comment("Force de l'eblouissement, en pour cent. A baisser en cas de sensibilite aux eclairs.")
                .translation("ondedechoc.configuration.eclair").defineInRange("eclair", 60, 0, 100);
        SHAKE = builder.comment("Force des secousses de la camera, en pour cent.")
                .translation("ondedechoc.configuration.secousse").defineInRange("secousse", 100, 0, 200);
        LINGER = builder.comment("Duree de la fumee qui reste, en pour cent.")
                .translation("ondedechoc.configuration.fumee").defineInRange("fumee", 100, 40, 250);
        SPEC = builder.build();
    }

    private Settings() {
    }

    public static boolean on(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static float share(ModConfigSpec.IntValue value) {
        return (SPEC.isLoaded() ? value.get() : value.getDefault()) / 100f;
    }
}
