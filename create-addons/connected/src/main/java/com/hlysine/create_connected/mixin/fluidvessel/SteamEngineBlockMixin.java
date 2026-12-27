package com.hlysine.create_connected.mixin.fluidvessel;

import com.hlysine.create_connected.content.fluidvessel.FluidVesselBlock;
import com.zurrtum.create.content.kinetics.steamEngine.SteamEngineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SteamEngineBlock.class)
public class SteamEngineBlockMixin {
    @Inject(method = "onPlace", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/fluids/tank/FluidTankBlock;updateBoilerState(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private void onPlaceVessel(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving, CallbackInfo ci) {
        FluidVesselBlock.updateBoilerState(level, pos.relative(SteamEngineBlock.getFacing(state).getOpposite()));
    }

    @Inject(method = "affectNeighborsAfterRemoval", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/fluids/tank/FluidTankBlock;updateBoilerState(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private void onRemoveVessel(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving, CallbackInfo ci) {
        FluidVesselBlock.updateBoilerState(level, pos.relative(SteamEngineBlock.getFacing(state).getOpposite()));
    }

    @Inject(method = "canAttach", at = @At("HEAD"), cancellable = true)
    private static void canAttach(LevelReader level, BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (FluidVesselBlock.isVessel(level.getBlockState(pos.relative(direction))))
            cir.setReturnValue(true);
    }
}
