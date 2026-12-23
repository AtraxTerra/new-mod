package dev.simulated_team.simulated.mixin.ponder;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.ponder.foundation.PonderScene;
import com.zurrtum.create.client.ponder.foundation.render.SceneRenderer;
import dev.simulated_team.simulated.mixin_interface.ponder.PonderSceneExtension;
import dev.simulated_team.simulated.ponder.ShadowFade;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SceneRenderer.class)
public class SceneRendererMixin {

    @Inject(method = "renderScene", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 1, shift = At.Shift.AFTER))
    private static void simulated$shadowTranslate(final CallbackInfo ci, @Local(argsOnly = true) final PoseStack poseStack, @Local(argsOnly = true) final PonderScene scene, @Local(argsOnly = true) final float partialTicks) {
        final Vec3 offset = ((PonderSceneExtension) scene).simulated$getShadowOffset(partialTicks);
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    @ModifyArg(method = "renderScene", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V"))
    private static SubmitNodeCollector.CustomGeometryRenderer simulated$shadowFade(final SubmitNodeCollector.CustomGeometryRenderer shadow, @Local(argsOnly = true) final PonderScene scene, @Local(argsOnly = true) final float partialTicks) {
        return new ShadowFade(shadow, ((PonderSceneExtension) scene).simulated$getBasePlateAnimationTimer(partialTicks));
    }
}
