package fr.atraxterra.ondedechoc.compat;

import com.hbm.entity.ModEntities;
import dev.engine_room.flywheel.api.lod.LodSurface;
import dev.engine_room.flywheel.api.lod.LodTerrain;
import dev.engine_room.flywheel.api.visualization.EntityVisualizer;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;
import fr.atraxterra.ondedechoc.OndeDeChoc;
import fr.atraxterra.ondedechoc.engine.Ground;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.concurrent.CompletableFuture;

/**
 * CrankShaft dessine lui-meme les champignons et les spheres de NTM, sans demander au jeu.
 * On enveloppe ce qu'il a prevu pour ces entites : celles que l'addon prend lui echappent,
 * les autres (addon regle sur « non », bombe dans le vide de NTM Space) lui restent.
 */
public final class Flywheel {

    private static boolean done;

    private Flywheel() {
    }

    /** A l'entree dans un monde : NTM et Leafia ont alors fini de s'inscrire. */
    public static void wrap() {
        if (done) {
            return;
        }
        done = true;
        int count = wrap(ModEntities.NUKE_TOREX.get()) + wrap(ModEntities.CLOUD_FLEIJA.get()) + wrap(ModEntities.CLOUD_RAINBOW.get())
                + wrap(ModEntities.CLOUD_SOLINIUM.get()) + wrap(ModEntities.EMP_BLAST.get());
        EntityType<?> leafia = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("leafia", "entity_cursed_torex")).orElse(null);
        if (leafia != null) {
            count += wrap(leafia);
        }
        OndeDeChoc.LOG.info("CrankShaft : {} entites de NTM passent par Onde de Choc", count);
    }

    /** Le relief au-dela des troncons du joueur, tel que CrankShaft le tient de Distant Horizons. */
    public static CompletableFuture<Ground.Relief> relief(double x, double z, float reach) {
        int radius = Math.min((int) reach + 2, 360);
        return LodTerrain.surface(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x) - radius, (int) Math.floor(z) - radius, radius * 2 + 1)
                .thenApply(surface -> surface == null ? null : (Ground.Relief) (bx, bz) -> {
                    boolean within = Math.abs(bx - x) < radius - 1 && Math.abs(bz - z) < radius - 1;
                    int top = within ? surface.top(bx, bz) : LodSurface.UNKNOWN;
                    return top == LodSurface.UNKNOWN ? Integer.MIN_VALUE : top;
                });
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> int wrap(EntityType<T> type) {
        EntityVisualizer<T> original = (EntityVisualizer<T>) VisualizerRegistry.getVisualizer(type);
        if (original == null) {
            return 0;
        }
        VisualizerRegistry.setVisualizer(type, new SimpleEntityVisualizer<>(
                (context, entity, partial) -> Ntm.takes(entity) ? null : original.createVisual(context, entity, partial),
                entity -> !Ntm.takes(entity) && original.skipVanillaRender(entity)));
        return 1;
    }
}
