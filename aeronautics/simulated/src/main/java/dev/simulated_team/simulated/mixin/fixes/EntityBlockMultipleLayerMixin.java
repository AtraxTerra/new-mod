package dev.simulated_team.simulated.mixin.fixes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Create Fly empties the array but keeps the count of what is in it, and the next frame crashes
 */
@Pseudo
@Mixin(targets = "com.zurrtum.create.client.catnip.render.EntityBlockMultipleLayer")
public class EntityBlockMultipleLayerMixin {
    @Shadow
    private static int index;

    @Inject(method = "clear()V", at = @At("TAIL"))
    private static void simulated$resetIndex(final CallbackInfo ci) {
        index = 0;
    }
}
