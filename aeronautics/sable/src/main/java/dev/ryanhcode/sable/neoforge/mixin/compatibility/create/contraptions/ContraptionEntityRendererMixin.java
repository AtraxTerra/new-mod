package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.contraptions;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.contraptions.render.ContraptionEntityRenderer;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Gives the parts of a contraption the camera in the coordinates of the sub-level it is on
 */
@Mixin(ContraptionEntityRenderer.class)
public class ContraptionEntityRendererMixin {

    @ModifyExpressionValue(method = "extractRenderState(Lcom/zurrtum/create/content/contraptions/AbstractContraptionEntity;Lcom/zurrtum/create/client/content/contraptions/render/ContraptionEntityRenderer$AbstractContraptionState;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 sable$localCamera(final Vec3 camera, @Local(argsOnly = true) final AbstractContraptionEntity entity) {
        return Sable.HELPER.getContaining(entity) instanceof final ClientSubLevel subLevel ? subLevel.renderPose().transformPositionInverse(camera) : camera;
    }
}
