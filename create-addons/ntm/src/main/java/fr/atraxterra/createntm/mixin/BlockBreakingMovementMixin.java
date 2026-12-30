package fr.atraxterra.createntm.mixin;

import com.zurrtum.create.content.contraptions.behaviour.MovementContext;
import com.zurrtum.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import fr.atraxterra.createntm.mining.DeepVeins;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The drills of a contraption over a vein of the bedrock. They do not hold it back as a block to break would, for the vein never goes:
 * they draw as long as they are there, and a train which stands at a station over it is a mine.
 */
@Mixin(BlockBreakingMovementBehaviour.class)
public abstract class BlockBreakingMovementMixin {
    @Unique
    private static final String PROGRESS = "CreateNtmVein";

    @Shadow
    protected abstract float getBlockBreakingSpeed(MovementContext context);

    @Shadow
    protected abstract void destroyBlock(MovementContext context, BlockPos breakingPos);

    /** The rest of Create takes it for the bedrock it lies in: a contraption stops against it, and a roller does not dig it up at its own pace. */
    @Inject(method = "canBreak", at = @At("HEAD"), cancellable = true)
    private void createntm$keepVein(Level world, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (DeepVeins.is(state)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "visitNewPosition", at = @At("HEAD"), cancellable = true)
    private void createntm$passVein(MovementContext context, BlockPos pos, CallbackInfo ci) {
        if (DeepVeins.is(context.world.getBlockState(pos))) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void createntm$workVein(MovementContext context, CallbackInfo ci) {
        if (context.world.isClientSide() || context.position == null) {
            return;
        }
        CompoundTag data = context.data;
        BlockPos pos = BlockPos.containing(context.position);
        if (!DeepVeins.is(context.world.getBlockState(pos))) {
            data.remove(PROGRESS);
            return;
        }
        ci.cancel();
        context.stall = false;
        // a contraption at rest has no speed of its own: its drills turn as those of a minecart do
        float progress = data.getFloatOr(PROGRESS, 0) + Math.max(1, getBlockBreakingSpeed(context)) / DeepVeins.hardness(context.world, pos);
        if (progress >= 10) {
            destroyBlock(context, pos);
            progress = 0;
        }
        data.putFloat(PROGRESS, progress);
        context.world.destroyBlockProgress(data.getIntOr("BreakerId", 0), pos, progress == 0 ? -1 : (int) progress);
    }
}
