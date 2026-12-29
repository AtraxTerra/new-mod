package com.jesz.createdieselgenerators.mixins.computer;

import com.zurrtum.create.api.contraption.BlockMovementChecks;
import com.zurrtum.create.api.contraption.BlockMovementChecks.CheckResult;
import dan200.computercraft.shared.integration.CreateIntegration;
import dan200.computercraft.shared.peripheral.modem.wired.CableBlock;
import dan200.computercraft.shared.peripheral.modem.wireless.WirelessModemBlock;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CC: Tweaked tells the mod "create" that its modems hold on to a block, by the classes of the official Create. Those of
 * Create Fly have other names and the game did not start with both: here it is told the same thing.
 */
@Mixin(value = CreateIntegration.class, remap = false)
public abstract class CreateIntegrationMixin {
    @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
    private static void createdieselgenerators$setupWithCreateFly(CallbackInfo ci) {
        BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) -> {
            Block block = state.getBlock();
            if (block instanceof WirelessModemBlock)
                return CheckResult.of(state.getValue(WirelessModemBlock.FACING) == direction);
            if (block instanceof CableBlock)
                return CheckResult.of(state.getValue(CableBlock.MODEM).getFacing() == direction);
            return CheckResult.PASS;
        });
        ci.cancel();
    }
}
