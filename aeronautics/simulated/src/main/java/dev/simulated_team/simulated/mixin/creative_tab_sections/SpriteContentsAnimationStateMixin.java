package dev.simulated_team.simulated.mixin.creative_tab_sections;

import dev.simulated_team.simulated.mixin_interface.AnimationStateExtension;
import dev.simulated_team.simulated.mixin_interface.SpriteContentsExtension;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteContents.AnimationState.class)
public class SpriteContentsAnimationStateMixin implements AnimationStateExtension {

    @Shadow
    private boolean isDirty;

    @Unique
    private SpriteContents simulated$contents;

    @Override
    public void simulated$setContents(final SpriteContents contents) {
        this.simulated$contents = contents;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void simulated$pause(final CallbackInfo ci) {
        if (this.simulated$contents != null && !((SpriteContentsExtension) this.simulated$contents).simulated$isPlaying()) {
            this.isDirty = false;
            ci.cancel();
        }
    }
}
