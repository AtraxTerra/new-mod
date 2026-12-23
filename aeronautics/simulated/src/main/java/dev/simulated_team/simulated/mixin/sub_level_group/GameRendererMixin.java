package dev.simulated_team.simulated.mixin.sub_level_group;

import com.mojang.blaze3d.textures.GpuTextureView;
import dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "lightmap", at = @At("HEAD"), cancellable = true)
    private void simulated$overrideLightmap(final CallbackInfoReturnable<GpuTextureView> cir) {
        final GpuTextureView lightmap = SimpleSubLevelGroupRenderer.getLightmapOverride();

        if (lightmap != null) {
            cir.setReturnValue(lightmap);
        }
    }
}
