package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import fr.atraxterra.createntm.mining.DeepVeins;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A drill works a vein of the bedrock: it is as good as breakable, with a hardness, and it does not go. */
@Mixin(BlockBreakingKineticBlockEntity.class)
public abstract class BlockBreakingBlockEntityMixin {
    @Shadow
    protected @Nullable BlockPos breakingPos;
    @Shadow
    protected int ticksUntilNextProgress;

    @Shadow
    protected abstract float getBreakSpeed();

    @Inject(method = "isBreakable", at = @At("HEAD"), cancellable = true)
    private static void createntm$workVein(BlockState state, float hardness, CallbackInfoReturnable<Boolean> cir) {
        if (DeepVeins.is(state)) {
            cir.setReturnValue(true);
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float createntm$veinHardness(BlockState state, BlockGetter level, BlockPos pos, Operation<Float> original) {
        return DeepVeins.is(state) ? DeepVeins.hardness(level, pos) : original.call(state, level, pos);
    }

    /** Create counts the wait to the next blow at the speed of the last one: on a vein, a drill which starts slowly would sulk for minutes. */
    @Inject(method = "onSpeedChanged", at = @At("TAIL"))
    private void createntm$hurry(float previous, CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        float speed = getBreakSpeed();
        if (ticksUntilNextProgress > 1 && speed > 0 && breakingPos != null && self.getLevel() != null && DeepVeins.is(self.getLevel().getBlockState(breakingPos))) {
            ticksUntilNextProgress = Math.min(ticksUntilNextProgress, (int) (DeepVeins.hardness(self.getLevel(), breakingPos) / speed));
        }
    }

    @Inject(method = "onBlockBroken", at = @At("HEAD"), cancellable = true)
    private void createntm$drawVein(BlockState state, CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (DeepVeins.is(state) && breakingPos != null) {
            ci.cancel();
            if (self.getLevel() instanceof ServerLevel level) {
                DeepVeins.deliver(level, self.getBlockPos(), breakingPos);
            }
        }
    }
}
