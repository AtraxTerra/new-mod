package dev.eriksonn.aeronautics.mixin.levitite;

import dev.eriksonn.aeronautics.client.render.LevititeRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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

    /**
     * In the game this and the two below end in the method above. In Sodium, which replaces all four, none does.
     */
    @Inject(method = "setBlockDirty(Lnet/minecraft/core/BlockPos;Z)V", at = @At("HEAD"))
    private void aeronautics$setLevititeBlockDirty(final BlockPos pos, final boolean playerChanged, final CallbackInfo ci) {
        aeronautics$setLevititeDirty(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1, pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }

    @Inject(method = "setBlocksDirty(IIIIII)V", at = @At("HEAD"))
    private void aeronautics$setLevititeBlocksDirty(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ, final CallbackInfo ci) {
        aeronautics$setLevititeDirty(minX - 1, minY - 1, minZ - 1, maxX + 1, maxY + 1, maxZ + 1);
    }

    @Inject(method = "setSectionDirtyWithNeighbors(III)V", at = @At("HEAD"))
    private void aeronautics$setLevititeDirtyWithNeighbors(final int x, final int y, final int z, final CallbackInfo ci) {
        aeronautics$setLevititeDirty(x - 1 << 4, y - 1 << 4, z - 1 << 4, x + 1 << 4, y + 1 << 4, z + 1 << 4);
    }

    @Unique
    private static void aeronautics$setLevititeDirty(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        for (int z = minZ >> 4; z <= maxZ >> 4; z++) {
            for (int x = minX >> 4; x <= maxX >> 4; x++) {
                for (int y = minY >> 4; y <= maxY >> 4; y++) {
                    LevititeRenderer.setDirty(x, y, z);
                }
            }
        }
    }

    @Inject(method = "allChanged", at = @At("TAIL"))
    private void aeronautics$rebuildLevitite(final CallbackInfo ci) {
        LevititeRenderer.clear();
    }
}
