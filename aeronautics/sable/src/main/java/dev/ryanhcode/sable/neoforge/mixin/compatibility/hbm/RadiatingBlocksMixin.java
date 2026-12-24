package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.hbm.PlotView;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * The same as {@link ContaminationUtilMixin} since HBM 1.0.5, where this skips the method it wraps.
 */
@Pseudo
@Mixin(targets = "com.hbm.blocks.machine.rbmk.RBMKDebrisRadiatingBlock", remap = false)
public class RadiatingBlocksMixin {

    @WrapMethod(method = "radiate(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V")
    private static void sable$viewFromPlot(final ServerLevel level, final BlockPos pos, final Operation<Void> original) {
        PlotView.run(level, pos, () -> original.call(level, pos));
    }
}
