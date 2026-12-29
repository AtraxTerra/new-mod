// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.mixins.vehicle;

import com.jesz.createdieselgenerators.content.diesel_engine.modular.ModularDieselEngineBlockEntity;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A modular engine taken onto a vehicle, or put back, looks for its neighbours again. Only there with Sable. */
@Mixin(value = SubLevelAssemblyHelper.class, remap = false)
public abstract class SubLevelAssemblyMixin {
    @Inject(method = "moveBlocks", at = @At("TAIL"))
    private static void createdieselgenerators$rejoinEngines(ServerLevel level, SubLevelAssemblyHelper.AssemblyTransform transform, Iterable<BlockPos> blocks, CallbackInfo ci) {
        ServerLevel landed = transform.getLevel();
        for (BlockPos pos : blocks)
            if (landed.getBlockEntity(transform.apply(pos)) instanceof ModularDieselEngineBlockEntity engine)
                engine.resetConnectivity();
    }
}
