package dev.ryanhcode.sable.neoforge.mixin.compatibility.crankshaft;

import dev.engine_room.flywheel.api.backend.RenderContext;
import dev.engine_room.flywheel.impl.visualization.VisualManagerImpl;
import dev.engine_room.flywheel.impl.visualization.VisualizationManagerImpl;
import dev.ryanhcode.sable.neoforge.mixinterface.compatibility.crankshaft.BlockEntityStorageExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.engine_room.flywheel.impl.visualization.VisualizationManagerImpl$RenderDispatcherImpl", remap = false)
public class RenderDispatcherImplMixin {

    @Shadow
    @Final
    VisualizationManagerImpl this$0;

    @Inject(method = "onStartLevelRender", at = @At("HEAD"))
    private void sable$onStartLevelRender(final RenderContext context, final CallbackInfo ci) {
        ((BlockEntityStorageExtension) ((VisualManagerImpl<?, ?>) this.this$0.blockEntities()).getStorage())
                .sable$updateEmbeddings(this.this$0.renderOrigin());
    }
}
