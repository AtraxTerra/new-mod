package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.ryanhcode.sable.Sable;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.FrustumIntersection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * These visuals test the frustum by themselves, with bounds in the coordinates of the plot
 */
@Pseudo
@Mixin(targets = {
        "dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual",
        "com.hbm.client.render.flywheel.HbmBlockEntityVisual"
}, remap = false)
public abstract class HbmBlockEntityVisualMixin extends AbstractBlockEntityVisual<BlockEntity> {

    private HbmBlockEntityVisualMixin(final VisualizationContext context, final BlockEntity blockEntity, final float partialTick) {
        super(context, blockEntity, partialTick);
    }

    @Inject(method = "isVisible(Lorg/joml/FrustumIntersection;)Z", at = @At("HEAD"), cancellable = true)
    private void sable$alwaysVisible(final FrustumIntersection frustum, final CallbackInfoReturnable<Boolean> cir) {
        if (Sable.HELPER.getContainingClient(this.pos) != null) {
            cir.setReturnValue(true);
        }
    }
}
