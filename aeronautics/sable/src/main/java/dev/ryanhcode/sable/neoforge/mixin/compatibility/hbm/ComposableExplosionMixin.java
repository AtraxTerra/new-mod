package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.hbm.PlotView;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * A charge on a sub-level does not always go off while its block entity is at work: a detonator, redstone, or its removal are enough.
 */
@Pseudo
@Mixin(targets = "com.hbm.explosion.vanillant.ComposableExplosion", remap = false)
public abstract class ComposableExplosionMixin {

    @WrapMethod(method = "explode", require = 0)
    private int sable$viewFromPlot(final Operation<Integer> original) {
        final ServerExplosion self = (ServerExplosion) (Object) this;
        final int[] broken = {0};
        PlotView.run(self.level(), BlockPos.containing(self.center()), () -> broken[0] = original.call());
        return broken[0];
    }
}
