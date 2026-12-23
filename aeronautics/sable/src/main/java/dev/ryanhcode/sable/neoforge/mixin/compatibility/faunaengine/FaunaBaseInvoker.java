package dev.ryanhcode.sable.neoforge.mixin.compatibility.faunaengine;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "net.magister.liberanimalium.chassis.FaunaBase", remap = false)
public interface FaunaBaseInvoker {

    @Invoker("setRoostPosition")
    void sable$setRoostPosition(BlockPos pos);
}
