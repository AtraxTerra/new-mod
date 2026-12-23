package dev.eriksonn.aeronautics.mixin.levitite;

import dev.eriksonn.aeronautics.client.render.LevititeRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applied before the mixin of Sable, which cancels the update of sections in plots
 */
@Mixin(value = LevelExtractor.class, priority = 900)
public class LevelExtractorMixin {

    @Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"))
    private void aeronautics$setLevititeDirty(final int x, final int y, final int z, final boolean playerChanged, final CallbackInfo ci) {
        LevititeRenderer.setDirty(x, y, z);
    }

    @Inject(method = "allChanged", at = @At("TAIL"))
    private void aeronautics$rebuildLevitite(final CallbackInfo ci) {
        LevititeRenderer.clear();
    }
}
