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
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {

    @Shadow
    private @Nullable ClientLevel level;

    @Inject(method = "allChanged", at = @At("TAIL"))
    private void sable$rebuildSubLevels(final CallbackInfo ci) {
        SubLevelRenderDispatcher.get().rebuild(this.level);
    }

    @Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void sable$setPlotSectionDirty(final int x, final int y, final int z, final boolean playerChanged, final CallbackInfo ci) {
        final SubLevelContainer container = this.level == null ? null : SubLevelContainer.getContainer(this.level);

        if (container == null || !container.inBounds(x, z)) {
            return;
        }

        ci.cancel();

        if (Sable.HELPER.getContaining(this.level, x, z) instanceof final ClientSubLevel subLevel && subLevel.getRenderData() != null) {
            subLevel.getRenderData().setDirty(x, y, z, playerChanged);
        }
    }

    /**
     * Block damage is shown at the distance of the block in the world.
     */
    @WrapOperation(method = "extractBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;distToCenterSqr(DDD)D"))
    private double sable$blockDamageDistance(final BlockPos instance, final double x, final double y, final double z, final Operation<Double> original) {
        return Sable.HELPER.distanceSquaredWithSubLevels(this.level, new net.minecraft.world.phys.Vec3(x, y, z), instance.getX() + 0.5, instance.getY() + 0.5, instance.getZ() + 0.5);
    }
}
