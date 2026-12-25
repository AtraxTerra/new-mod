package fr.atraxterra.ondedechoc.compat;

import com.hbm.client.TorexClientFX;
import com.hbm.entity.effect.CloudFleijaEntity;
import com.hbm.entity.effect.CloudFleijaRainbowEntity;
import com.hbm.entity.effect.CloudSoliniumEntity;
import com.hbm.entity.effect.EMPBlastEntity;
import com.hbm.entity.effect.NukeTorexEntity;
import com.hbm.particle.HbmEffectNT;
import com.hbm.sound.ModSounds;
import fr.atraxterra.ondedechoc.OndeDeChoc;
import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.client.Sounds;
import fr.atraxterra.ondedechoc.fx.Blast;
import fr.atraxterra.ondedechoc.fx.Burst;
import fr.atraxterra.ondedechoc.fx.Mushroom;
import fr.atraxterra.ondedechoc.fx.Orb;
import fr.atraxterra.ondedechoc.mixin.TorexSimulations;
import fr.atraxterra.ondedechoc.render.Fire;
import fr.atraxterra.ondedechoc.render.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Le lien avec NTM NEXT : ce que ses explosions demandent au client, et l'effet de l'addon
 * qui y repond. Chaque methode rend vrai si l'addon s'en charge ; NTM ne dessine alors rien.
 */
public final class Ntm {

    /** Leafia, qui remplace le champignon et les spheres de NTM par les siens. */
    public static final boolean LEAFIA = ModList.get().isLoaded("leafia");
    private static final String LEAFIA_TOREX = "com.leafia.entity.effect.LeafiaTorexEntity";

    /** Les entites deja vues, pour n'ouvrir qu'un effet par entite. */
    private static final WeakHashMap<Entity, Mushroom> MUSHROOMS = new WeakHashMap<>();
    private static final List<Entity> ARRIVING = new ArrayList<>();

    private Ntm() {
    }

    private static boolean draws(ModConfigSpec.BooleanValue kind) {
        return Settings.on(kind) && Renderer.works();
    }

    // ------------------------------------------------------------------ explosions ordinaires

    /** L'effet « standard » de NTM : celui de la plupart de ses explosions, avec leur puissance. */
    public static boolean standard(double x, double y, double z, float size) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !draws(Settings.BLASTS)) {
            return false;
        }
        Blast.start(level, x, y, z, size * 1.15f, Fire.PLAIN);
        return true;
    }

    /** Le petit effet : grenades, roquettes, mines, dynamite. */
    public static boolean small(double x, double y, double z, float cloudScale, float cloudSpeed) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !draws(Settings.BLASTS)) {
            return false;
        }
        crack(x, y, z, 200f, 100f, ModSounds.WEAPON_EXPLOSION_SMALL_NEAR.get(), ModSounds.WEAPON_EXPLOSION_SMALL_FAR.get());
        Blast.start(level, x, y, z, 0.6f + cloudScale * 1.05f + cloudSpeed * 1.1f, Fire.PLAIN);
        return true;
    }

    /** Les effets nommes : C4, obus, missiles, et le champignon d'un reacteur qui saute. */
    public static boolean effect(HbmEffectNT effect, Level world, double x, double y, double z, float scale) {
        if (!(world instanceof ClientLevel level)) {
            return false;
        }
        float radius;
        float range;
        switch (effect) {
            case ExplosionSmall -> {
                radius = 11f;
                range = 150f;
            }
            case ExplosionStandard -> {
                radius = 18f;
                range = 200f;
            }
            case ExplosionLarge -> {
                radius = 28f;
                range = 350f;
            }
            case RBMKMush -> {
                if (!draws(Settings.NUKES)) {
                    return false;
                }
                Mushroom.start(level, x, y, z, 0.03f + scale * 0.013f, Fire.PLAIN, 0).quiet();
                return true;
            }
            default -> {
                return false;
            }
        }
        if (!draws(Settings.BLASTS)) {
            return false;
        }
        crack(x, y, z, range, 1000f, ModSounds.WEAPON_EXPLOSION_LARGE_NEAR.get(), ModSounds.WEAPON_EXPLOSION_LARGE_FAR.get());
        Blast.start(level, x, y, z, radius, Fire.PLAIN);
        return true;
    }

    /** Une ogive de poche ; son bruit vient du serveur, il reste celui de NTM. */
    public static boolean muke(double x, double y, double z, float scale, boolean balefire) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !draws(Settings.NUKES)) {
            return false;
        }
        Mushroom.start(level, x, y, z, scale, balefire ? Fire.BALE : Fire.PLAIN, 0);
        return true;
    }

    public static boolean antimatter(double x, double y, double z, float scale) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !draws(Settings.ENERGY)) {
            return false;
        }
        Burst.start(level, x, y, z, scale, Fire.AMAT);
        return true;
    }

    /** Le claquement d'origine, que NTM joue dans la meme methode que son effet. */
    private static void crack(double x, double y, double z, float range, float volume, SoundEvent near, SoundEvent far) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null) {
            return;
        }
        float dist = (float) Math.sqrt(game.player.getEyePosition().distanceToSqr(x, y, z));
        if (dist <= range) {
            RandomSource random = RandomSource.create();
            game.getSoundManager().playDelayed(new SimpleSoundInstance(dist <= range * 0.4f ? near : far, SoundSource.BLOCKS, volume,
                    0.9f + random.nextFloat() * 0.2f, random, x, y, z), (int) (dist / 8.575f));
        }
    }

    // ------------------------------------------------------------------ champignons

    /** NTM laisse les autres mods conduire son champignon : on s'inscrit a cette porte. */
    public static void register() {
        NukeTorexEntity.registerSimulation(new NukeTorexEntity.Simulation() {
            @Override
            public boolean claims(NukeTorexEntity torex) {
                return takes(torex);
            }

            @Override
            public int tick(NukeTorexEntity torex, int age, boolean live) {
                if (live) {
                    grow(torex, false);
                    if (!Sounds.on() && age < 150) {
                        TorexClientFX.shockwaveArrival(torex);
                    }
                }
                return 0;
            }
        });
    }

    /** Un champignon de Leafia avance d'un pas ; vrai si l'addon le dessine. */
    public static boolean leafia(NukeTorexEntity torex, boolean live) {
        if (!takes(torex)) {
            return false;
        }
        if (live) {
            grow(torex, true);
        }
        return true;
    }

    private static void grow(NukeTorexEntity torex, boolean leafia) {
        if (!(torex.level() instanceof ClientLevel level)) {
            return;
        }
        Mushroom mushroom = MUSHROOMS.get(torex);
        // deux entites de meme numero se valent, meme d'une partie a l'autre : on verifie que c'est bien elle
        if (mushroom == null || !mushroom.follows(torex)) {
            float scale = (float) torex.getScaleVal();
            mushroom = Mushroom.at(level, torex.getX(), torex.getY(), torex.getZ());
            if (mushroom == null) {
                mushroom = Mushroom.start(level, torex.getX(), torex.getY(), torex.getZ(), scale, fire(torex, leafia), torex.age());
                if (!Sounds.on()) {
                    mushroom.quiet();
                } else {
                    mushroom.arriving(original(torex, scale, leafia));
                    if (leafia) {
                        mushroom.pushing(scale * 100f);
                    }
                }
            }
            mushroom.anchoredTo(torex);
            MUSHROOMS.put(torex, mushroom);
        }
        mushroom.sync(torex.age());
    }

    private static Fire fire(NukeTorexEntity torex, boolean leafia) {
        return switch (torex.getTorexType()) {
            case 0 -> Fire.PLAIN;
            case 1 -> Fire.BALE;
            // le type 2 est l'antimatiere pour NTM Space, le digamma pour Leafia
            case 2 -> leafia ? Fire.DIGAMMA : Fire.AMAT;
            default -> Fire.COLD;
        };
    }

    /** Le bruit d'origine, joue quand notre onde arrive au joueur : celui de NTM, ou celui de Leafia. */
    private static Mushroom.Arrival original(NukeTorexEntity torex, float scale, boolean leafia) {
        if (!leafia) {
            return (level, x, y, z, dist) -> level.playLocalSound(x, y, z, ModSounds.NUCLEAR_EXPLOSION.get(), SoundSource.HOSTILE, 10_000f, 1f, false);
        }
        if (!LeafiaTorex.loud(torex)) {
            return null;
        }
        float force = scale * 100f;
        return (level, x, y, z, dist) -> {
            String name = "nuke";
            if (force <= 48f) {
                name = "muke_explosion";
            } else if (force <= 128f) {
                name = "nuke_s";
            } else if (dist <= 100 + Math.pow(force, 0.95)) {
                name = "nuke_n";
            } else if (dist > 300f + force + Math.pow(force, 0.8) * 2.0) {
                name = "nuke_d";
            }
            SoundEvent sound = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("leafia", "weapon." + name));
            level.playLocalSound(x, y, z, sound, SoundSource.AMBIENT, Math.max(15f, force * 15f), 0.8f + level.getRandom().nextFloat() * 0.2f, false);
        };
    }

    // ------------------------------------------------------------------ spheres d'energie

    /** Une entite entre dans le monde du joueur : ses reglages n'arrivent qu'apres, on attend un instant. */
    public static void arrives(Entity entity) {
        if (sphere(entity) && takes(entity)) {
            ARRIVING.add(entity);
        }
    }

    public static void tick(ClientLevel level) {
        for (int i = ARRIVING.size() - 1; i >= 0; i--) {
            Entity entity = ARRIVING.get(i);
            if (entity.isRemoved() || entity.level() != level) {
                ARRIVING.remove(i);
            } else if (entity.tickCount >= 1 && reach(entity) > 0) {
                ARRIVING.remove(i);
                open(level, entity);
            }
        }
    }

    private static void open(ClientLevel level, Entity entity) {
        int reach = reach(entity);
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        if (entity instanceof EMPBlastEntity) {
            Orb.follow(level, x, y, z, reach, reach / 20f, Fire.SPARK, false, true, () -> entity.isRemoved() ? -1f : radius(entity));
            return;
        }
        // dans NTM seul, la sphere du schrabidium grandit deux fois plus vite, et finit avant son entite
        boolean quick = entity instanceof CloudFleijaEntity && !LEAFIA;
        float top = quick ? reach * 0.84f : reach;
        Fire fire = entity instanceof CloudFleijaEntity ? Fire.SCHRAB : entity instanceof CloudSoliniumEntity ? Fire.SPARK : Fire.AMAT;
        Orb.follow(level, x, y, z, top, quick ? reach * 0.021f : reach / 20f, fire, entity instanceof CloudFleijaRainbowEntity, false, () -> {
            float now = quick ? radius(entity) * 2f : radius(entity);
            return entity.isRemoved() || now >= top ? -1f : now;
        });
    }

    private static boolean sphere(Entity entity) {
        return entity instanceof CloudFleijaEntity || entity instanceof CloudFleijaRainbowEntity
                || entity instanceof CloudSoliniumEntity || entity instanceof EMPBlastEntity;
    }

    private static int reach(Entity entity) {
        return switch (entity) {
            case CloudFleijaEntity cloud -> cloud.getMaxAge();
            case CloudFleijaRainbowEntity cloud -> cloud.getMaxAge();
            case CloudSoliniumEntity cloud -> cloud.getMaxAge();
            case EMPBlastEntity blast -> blast.getMaxAge();
            default -> 0;
        };
    }

    private static float radius(Entity entity) {
        return switch (entity) {
            case CloudFleijaEntity cloud -> cloud.scale;
            case CloudFleijaRainbowEntity cloud -> cloud.scale;
            case CloudSoliniumEntity cloud -> cloud.scale;
            case EMPBlastEntity blast -> blast.scale;
            default -> 0f;
        };
    }

    // ------------------------------------------------------------------ ce que NTM ne dessine plus

    public static boolean drawsEnergy() {
        return draws(Settings.ENERGY);
    }

    /** L'addon dessine-t-il cette entite a la place de NTM ? */
    public static boolean takes(Entity entity) {
        if (entity instanceof NukeTorexEntity torex) {
            if (!draws(Settings.NUKES)) {
                return false;
            }
            if (torex.getClass().getName().equals(LEAFIA_TOREX)) {
                return true;
            }
            for (NukeTorexEntity.Simulation other : TorexSimulations.simulations()) {
                // NTM Space a sa propre explosion dans le vide
                if (!other.getClass().getName().startsWith(OndeDeChoc.class.getPackageName()) && other.claims(torex)) {
                    return false;
                }
            }
            return true;
        }
        return sphere(entity) && draws(Settings.ENERGY);
    }
}
