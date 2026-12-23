package dev.simulated_team.simulated.neoforge.mixin.diagram;

import com.zurrtum.create.client.flywheel.impl.visualization.VisualizationManagerImpl;
import net.minecraft.world.level.LevelAccessor;
import dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VisualizationManagerImpl.class)
public abstract class VisualizationManagerImplMixin {

    /**
     * What Flywheel draws is only in the level, so that everything has to be rendered normally elsewhere
     */
    @Inject(method = "supportsVisualization", at = @At("HEAD"), cancellable = true)
    private static void simulated$supportsVisualization(final LevelAccessor level, final CallbackInfoReturnable<Boolean> cir) {
        if (SimpleSubLevelGroupRenderer.isRendering()) {
            cir.setReturnValue(false);
        }
    }
}
