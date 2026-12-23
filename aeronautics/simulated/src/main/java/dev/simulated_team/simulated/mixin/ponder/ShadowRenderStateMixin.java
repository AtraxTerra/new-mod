package dev.simulated_team.simulated.mixin.ponder;

import dev.simulated_team.simulated.ponder.ShadowFade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(targets = "com.zurrtum.create.client.ponder.foundation.render.SceneRenderer$ShadowRenderState")
public class ShadowRenderStateMixin {

    @ModifyConstant(method = "addBlackVertex", constant = @Constant(intValue = 0x66_000000))
    private static int simulated$shadowFade(final int color) {
        return ShadowFade.apply(color);
    }
}
