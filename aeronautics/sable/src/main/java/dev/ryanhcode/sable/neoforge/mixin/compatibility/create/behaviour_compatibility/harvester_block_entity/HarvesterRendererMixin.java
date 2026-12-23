package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.behaviour_compatibility.harvester_block_entity;

import com.mojang.math.Axis;
import com.zurrtum.create.client.content.contraptions.actors.harvester.HarvesterRenderer;
import com.zurrtum.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.create.harvester.HarvesterLerpedSpeed;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Turns the blades of a harvester with the movement of its sub-level
 */
@Mixin(HarvesterRenderer.class)
public class HarvesterRendererMixin {

    @Inject(method = "extractRenderState(Lcom/zurrtum/create/content/contraptions/actors/harvester/HarvesterBlockEntity;Lcom/zurrtum/create/client/content/contraptions/actors/harvester/HarvesterRenderer$HarvesterRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V", at = @At("TAIL"))
    private void sable$smoothSpeed(final HarvesterBlockEntity be, final HarvesterRenderer.HarvesterRenderState state, final float partialTick, final Vec3 camera, final ModelFeatureRenderer.CrumblingOverlay crumblingOverlay, final CallbackInfo ci) {
        if (be.getAnimatedSpeed() == 0) {
            state.angle = Axis.XN.rotationDegrees(-((HarvesterLerpedSpeed) be).sable$getLerpedFloat().getValue(partialTick));
        }
    }
}
