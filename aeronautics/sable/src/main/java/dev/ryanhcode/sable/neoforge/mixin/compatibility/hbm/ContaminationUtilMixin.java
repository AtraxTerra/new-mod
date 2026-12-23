package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.hbm.PlotView;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Blocks also radiate outside of the tick of block entities.
 */
@Pseudo
@Mixin(targets = "com.hbm.util.ContaminationUtil", remap = false)
public class ContaminationUtilMixin {

    @WrapMethod(method = "radiate(Lnet/minecraft/world/level/Level;DDDDD)V")
    private static void sable$viewFromPlot(final Level level, final double x, final double y, final double z, final double range, final double rads, final Operation<Void> original) {
        PlotView.run(level, BlockPos.containing(x, y, z), () -> original.call(level, x, y, z, range, rads));
    }
}
