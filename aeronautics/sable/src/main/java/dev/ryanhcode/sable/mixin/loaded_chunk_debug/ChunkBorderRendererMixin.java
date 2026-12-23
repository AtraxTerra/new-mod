package dev.ryanhcode.sable.mixin.loaded_chunk_debug;

import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.SableClientConfig;
import dev.ryanhcode.sable.mixinhelpers.loaded_chunk_debug.SableChunkDebugRenderer;
import net.minecraft.client.renderer.debug.ChunkBorderRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkBorderRenderer.class)
public class ChunkBorderRendererMixin {

    @Inject(at = @At("HEAD"), method = "emitGizmos", cancellable = true)
    private void sable$drawLoadedChunks(final CallbackInfo ci, @Local(argsOnly = true, ordinal = 1) final double camY) {
        if (SableClientConfig.DEBUG_DRAW_LOADED_CHUNKS.getAsBoolean()) {
            ci.cancel();
            SableChunkDebugRenderer.emitGizmos(camY);
        }
    }
}
