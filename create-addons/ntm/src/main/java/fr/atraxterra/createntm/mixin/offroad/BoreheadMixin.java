package fr.atraxterra.createntm.mixin.offroad;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.atraxterra.createntm.mining.DeepVeins;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The borehead of Create: Offroad over a vein of the bedrock. */
@Pseudo
@Mixin(targets = "dev.ryanhcode.offroad.handlers.server.MultiMiningServerManager$BlockBreakingData", remap = false)
public abstract class BoreheadMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float createntm$veinHardness(BlockState state, BlockGetter level, BlockPos pos, Operation<Float> original) {
        return DeepVeins.is(state) ? DeepVeins.hardness(level, pos) : original.call(state, level, pos);
    }
}
