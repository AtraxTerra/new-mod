// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.mixins;

import com.jesz.createdieselgenerators.content.diesel_engine.huge.PoweredEngineShaftBlock;
import com.zurrtum.create.content.kinetics.simpleRelays.ShaftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShaftBlock.class)
public class ShaftBlockMixin {

    @Inject(method = "pickCorrectShaftType", at = @At("HEAD"), remap = false, cancellable = true)
    private static void pickCorrectShaftType(BlockState stateForPlacement, Level level, BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        if (PoweredEngineShaftBlock.stillValid(stateForPlacement, level, pos))
            cir.setReturnValue(PoweredEngineShaftBlock.getEquivalent(stateForPlacement));
    }
}
