package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * HBM looks along a line block after block, and loads every chunk on the way. From a sub-level to an entity of the level this is a line of
 * millions of blocks: the server stopped for good. Whatever is that far away is out of sight.
 */
@Pseudo
@Mixin(targets = "com.hbm.util.LineOfSight", remap = false)
public abstract class LineOfSightMixin {
    @Unique
    private static final double sable$FARTHEST = 10_000.0 * 10_000.0;

    @Inject(method = "walk", at = @At("HEAD"), cancellable = true, require = 0)
    private static void sable$notAcrossThePlotgrid(final CallbackInfoReturnable<Long> cir, @Local(argsOnly = true) final ClipContext ray) {
        if (ray.getFrom().distanceToSqr(ray.getTo()) > sable$FARTHEST) {
            // the cell which is in the way
            cir.setReturnValue(BlockPos.containing(ray.getFrom()).asLong());
        }
    }
}
