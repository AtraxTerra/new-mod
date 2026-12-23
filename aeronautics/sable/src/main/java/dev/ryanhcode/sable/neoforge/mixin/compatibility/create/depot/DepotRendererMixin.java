package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.depot;

import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.logistics.depot.DepotRenderer;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Makes upright items on depots of sub-levels face the camera
 */
@Mixin(DepotRenderer.class)
public class DepotRendererMixin {

    @ModifyVariable(method = "renderItem", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static Vec3 sable$renderViewEntityPosition(final Vec3 camera, @Local(argsOnly = true, ordinal = 0) final Vec3 itemPosition) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(itemPosition);
        return subLevel != null ? subLevel.renderPose().transformPositionInverse(camera) : camera;
    }
}
