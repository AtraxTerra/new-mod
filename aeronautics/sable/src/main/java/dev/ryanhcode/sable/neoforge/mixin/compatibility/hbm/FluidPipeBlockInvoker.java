package dev.ryanhcode.sable.neoforge.mixin.compatibility.hbm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.hbm.blocks.network.FluidPipeBlock", remap = false)
public interface FluidPipeBlockInvoker {

    @Invoker("pipeFluidAt")
    static Fluid sable$pipeFluidAt(final LevelReader level, final BlockPos pos) {
        throw new AssertionError();
    }

    @Invoker("retypeNode")
    static boolean sable$retypeNode(final ServerLevel level, final long pos, final Fluid fluid) {
        throw new AssertionError();
    }
}
