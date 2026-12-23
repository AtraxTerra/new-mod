package dev.ryanhcode.sable.neoforge.mixin.compatibility.flywheel;

import com.zurrtum.create.client.flywheel.api.backend.RenderContext;
import com.zurrtum.create.client.flywheel.impl.visualization.VisualManagerImpl;
import com.zurrtum.create.client.flywheel.impl.visualization.VisualizationManagerImpl;
import dev.ryanhcode.sable.neoforge.compatibility.flywheel.FlywheelCompatNeoForge;
import dev.ryanhcode.sable.neoforge.mixinterface.compatibility.flywheel.BlockEntityStorageExtension;
import org.spongepowered.asm.mixin.Final;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.zurrtum.create.client.flywheel.impl.visualization.VisualizationManagerImpl$RenderDispatcherImpl")
public class RenderDispatcherImplMixin {

    @Shadow @Final private VisualizationManagerImpl this$0;

    @Inject(method = "onStartLevelRender", at = @At("HEAD"))
    private void sable$onStartLevelRender(final RenderContext ctx, final CallbackInfo ci) {
        FlywheelCompatNeoForge.preVisualizationFrame(Minecraft.getInstance().level, ctx.partialTick());
        ((BlockEntityStorageExtension) ((VisualManagerImpl) this.this$0.blockEntities()).getStorage())
                .sable$preFlywheelFrame();
    }

}
