package fr.atraxterra.createntm.client;

import com.hbm.entity.logic.BomberEntity;
import com.hbm.entity.ModEntities;
import dev.engine_room.flywheel.api.visual.EntityVisual;
import dev.engine_room.flywheel.api.visualization.EntityVisualizer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;

/**
 * The planes an addon of NTM adds to its bombers (the airliner of HBM Space): NTM draws them itself, but its visuals for
 * CrankShaft only know its own nine and took the game of everybody around down. They are left to NTM's renderer.
 */
final class AddonBombers implements EntityVisualizer<BomberEntity> {
    private static final int OWN_STYLES = 9;

    private final EntityVisualizer<? super BomberEntity> own;

    private AddonBombers(EntityVisualizer<? super BomberEntity> own) {
        this.own = own;
    }

    static void register() {
        var type = ModEntities.BOMBER.get();
        EntityVisualizer<? super BomberEntity> own = VisualizerRegistry.getVisualizer(type);
        if (own != null) {
            VisualizerRegistry.setVisualizer(type, new AddonBombers(own));
        }
    }

    private static boolean added(BomberEntity bomber) {
        return bomber.getStyle() < 0 || bomber.getStyle() >= OWN_STYLES;
    }

    @Override
    public EntityVisual<? super BomberEntity> createVisual(VisualizationContext context, BomberEntity bomber, float partialTick) {
        return added(bomber) ? new Nothing() : own.createVisual(context, bomber, partialTick);
    }

    @Override
    public boolean skipVanillaRender(BomberEntity bomber) {
        return !added(bomber) && own.skipVanillaRender(bomber);
    }

    private static final class Nothing implements EntityVisual<BomberEntity> {
        @Override
        public void update(float partialTick) {
        }

        @Override
        public void delete() {
        }
    }
}
