package fr.atraxterra.ondedechoc;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

/** Les reglages du joueur : fichier config/ondedechoc-client.toml, ou l'ecran des mods. */
public final class Settings {

    /** La finesse des effets : la part des bouffees, et celle des pixels de l'ecran calcules. */
    public enum Quality implements TranslatableEnum {
        BASSE(0.40f, 0.34f),
        NORMALE(0.70f, 0.50f),
        HAUTE(1.00f, 0.50f),
        ULTRA(1.50f, 1.00f);

        public final float detail;
        public final float screen;

        Quality(float detail, float screen) {
            this.detail = detail;
            this.screen = screen;
        }

        @Override
        public Component getTranslatedName() {
            return Component.translatable("ondedechoc.qualite." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.EnumValue<Quality> QUALITY;
    public static final ModConfigSpec.BooleanValue BLASTS;
    public static final ModConfigSpec.BooleanValue NUKES;
    public static final ModConfigSpec.BooleanValue ENERGY;
    public static final ModConfigSpec.BooleanValue VANILLA;
    public static final ModConfigSpec.BooleanValue LIGHT;
    public static final ModConfigSpec.BooleanValue AIR;
    public static final ModConfigSpec.BooleanValue SOUNDS;
    public static final ModConfigSpec.IntValue GLARE;
    public static final ModConfigSpec.IntValue SHAKE;
    public static final ModConfigSpec.IntValue LINGER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        QUALITY = builder.comment("Finesse des effets : BASSE, NORMALE, HAUTE ou ULTRA.")
                .translation("ondedechoc.configuration.qualite").defineEnum("qualite", Quality.HAUTE);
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
        AIR = builder.comment("L'onde de choc deforme l'air.")
                .translation("ondedechoc.configuration.onde").define("onde", true);
        SOUNDS = builder.comment("Les sons de l'addon : souffle, grondement, echo.")
                .translation("ondedechoc.configuration.sons").define("sons", true);
        GLARE = builder.comment("Force de l'eblouissement, en pour cent. A baisser en cas de sensibilite aux eclairs.")
                .translation("ondedechoc.configuration.eclair").defineInRange("eclair", 80, 0, 100);
        SHAKE = builder.comment("Force des secousses de la camera, en pour cent.")
                .translation("ondedechoc.configuration.secousse").defineInRange("secousse", 100, 0, 200);
        LINGER = builder.comment("Duree de la fumee qui reste, en pour cent.")
                .translation("ondedechoc.configuration.fumee").defineInRange("fumee", 100, 40, 300);
        SPEC = builder.build();
    }

    private Settings() {
    }

    public static Quality quality() {
        return SPEC.isLoaded() ? QUALITY.get() : Quality.HAUTE;
    }

    public static boolean on(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static float share(ModConfigSpec.IntValue value) {
        return (SPEC.isLoaded() ? value.get() : value.getDefault()) / 100f;
    }
}
