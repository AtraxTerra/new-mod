package dev.simulated_team.simulated.mixin.creative_tab_sections;

import dev.simulated_team.simulated.mixin_interface.SpriteContentsExtension;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteContents.AnimationState.class)
public class SpriteContentsAnimationStateMixin {

    @Shadow
    private boolean isDirty;

    @Shadow
    @Final
    SpriteContents this$0;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void simulated$pause(final CallbackInfo ci) {
        if (!((SpriteContentsExtension) this.this$0).simulated$isPlaying()) {
            this.isDirty = false;
            ci.cancel();
        }
    }
}
