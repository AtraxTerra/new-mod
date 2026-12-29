package dev.ryanhcode.sable.mixin.sublevel_render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderDispatcher;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applied after Sodium, which overwrites the methods that mark sections.
 */
@Mixin(value = LevelExtractor.class, priority = 2000)
public abstract class LevelExtractorMixin {

    @Shadow
    private @Nullable ClientLevel level;

    @Inject(method = "allChanged", at = @At("TAIL"))
    private void sable$rebuildSubLevels(final CallbackInfo ci) {
        SubLevelRenderDispatcher.get().rebuild(this.level);
    }

    /**
     * Not reached with Sodium, which has a loop of its own.
     */
    @Inject(method = "extractVisibleBlockEntities(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/renderer/culling/Frustum;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getGloballyRenderedBlockEntities()Ljava/util/Set;"))
    private void sable$onGlobalBlockEntities(final CallbackInfo ci) {
        SubLevelRenderDispatcher.get().onGlobalBlockEntitiesExtracted();
    }

    @Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void sable$setPlotSectionDirty(final int x, final int y, final int z, final boolean playerChanged, final CallbackInfo ci) {
        if (this.sable$setPlotSectionsDirty(x, y, z, x, y, z, playerChanged)) {
            ci.cancel();
        }
    }

    /**
     * In the game this and the two below end in the method above. In Sodium, which replaces all four, none does.
     */
    @Inject(method = "setBlockDirty(Lnet/minecraft/core/BlockPos;Z)V", at = @At("HEAD"), cancellable = true)
    private void sable$setPlotBlockDirty(final BlockPos pos, final boolean playerChanged, final CallbackInfo ci) {
        if (this.sable$setPlotBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ(), playerChanged)) {
            ci.cancel();
        }
    }

    @Inject(method = "setBlocksDirty(IIIIII)V", at = @At("HEAD"), cancellable = true)
    private void sable$setPlotBlocksDirty(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ, final CallbackInfo ci) {
        if (this.sable$setPlotBlocksDirty(minX, minY, minZ, maxX, maxY, maxZ, false)) {
            ci.cancel();
        }
    }

    @Inject(method = "setSectionDirtyWithNeighbors(III)V", at = @At("HEAD"), cancellable = true)
    private void sable$setPlotSectionDirtyWithNeighbors(final int x, final int y, final int z, final CallbackInfo ci) {
        if (this.sable$setPlotSectionsDirty(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1, false)) {
            ci.cancel();
        }
    }

    @Unique
    private boolean sable$setPlotBlocksDirty(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ, final boolean playerChanged) {
        return this.sable$setPlotSectionsDirty(
                SectionPos.blockToSectionCoord(minX - 1), SectionPos.blockToSectionCoord(minY - 1), SectionPos.blockToSectionCoord(minZ - 1),
                SectionPos.blockToSectionCoord(maxX + 1), SectionPos.blockToSectionCoord(maxY + 1), SectionPos.blockToSectionCoord(maxZ + 1),
                playerChanged);
    }

    /**
     * @return if the sections are those of plots, which the level does not draw itself
     */
    @Unique
    private boolean sable$setPlotSectionsDirty(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ, final boolean playerChanged) {
        final SubLevelContainer container = this.level == null ? null : SubLevelContainer.getContainer(this.level);

        if (container == null || !container.inBounds(minX, minZ) && !container.inBounds(maxX, maxZ)) {
            return false;
        }

        for (int z = minZ; z <= maxZ; z++) {
            for (int x = minX; x <= maxX; x++) {
                if (container.inBounds(x, z) && Sable.HELPER.getContaining(this.level, x, z) instanceof final ClientSubLevel subLevel && subLevel.getRenderData() != null) {
                    for (int y = minY; y <= maxY; y++) {
                        subLevel.getRenderData().setDirty(x, y, z, playerChanged);
                    }
                }
            }
        }
        return true;
    }

    /**
     * Block damage is shown at the distance of the block in the world.
     */
    @WrapOperation(method = "extractBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;distToCenterSqr(DDD)D"))
    private double sable$blockDamageDistance(final BlockPos instance, final double x, final double y, final double z, final Operation<Double> original) {
        return Sable.HELPER.distanceSquaredWithSubLevels(this.level, new net.minecraft.world.phys.Vec3(x, y, z), instance.getX() + 0.5, instance.getY() + 0.5, instance.getZ() + 0.5);
    }
}
