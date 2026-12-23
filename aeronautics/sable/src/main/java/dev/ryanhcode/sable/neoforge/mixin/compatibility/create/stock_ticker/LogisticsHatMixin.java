package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.stock_ticker;

import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.equipment.hats.HatState;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
import com.zurrtum.create.content.logistics.stockTicker.StockTickerBlock;
import dev.ryanhcode.sable.Sable;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A stock keeper sitting on a sub-level is outside of it, so Create does not find the stock ticker next to their seat
 */
@Mixin(value = LivingEntityRenderer.class, priority = 1500)
public class LogisticsHatMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void sable$addHat(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks, final CallbackInfo ci) {
        if (!(entity.getVehicle() instanceof final SeatEntity seat) || Sable.HELPER.getContaining(seat) == null) {
            return;
        }

        final HatState hatState = (HatState) state;

        if (hatState.create$getHat() == null && sable$isNextToOneStockTicker(seat.level(), seat.blockPosition())) {
            hatState.create$updateHatInfo(entity);
            hatState.create$setHat(AllPartialModels.LOGISTICS_HAT);
        }
    }

    @Unique
    private static boolean sable$isNextToOneStockTicker(final Level level, final BlockPos pos) {
        int count = 0;

        for (final Direction direction : Iterate.horizontalDirections) {
            for (final int y : Iterate.zeroAndOne) {
                if (level.getBlockState(pos.relative(direction).above(y)).getBlock() instanceof StockTickerBlock) {
                    count++;
                }
            }
        }

        return count == 1;
    }
}
