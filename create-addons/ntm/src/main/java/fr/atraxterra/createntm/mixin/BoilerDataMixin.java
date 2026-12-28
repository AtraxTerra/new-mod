package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.fluids.tank.BoilerData;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import fr.atraxterra.createntm.heat.HeatPorts;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A boiler of Create over a heater of NTM. */
@Mixin(BoilerData.class)
public abstract class BoilerDataMixin {
    @Shadow
    public boolean needsHeatLevelUpdate;

    @Unique
    private final Long2IntOpenHashMap createntm$levels = new Long2IntOpenHashMap();
    @Unique
    private int createntm$wait;

    @Shadow
    public abstract boolean isActive();

    @Inject(method = "tick", at = @At("HEAD"))
    private void createntm$takeHeat(FluidTankBlockEntity controller, CallbackInfo ci) {
        if (!controller.getLevel().isClientSide() && this.isActive() && --this.createntm$wait <= 0) {
            this.createntm$wait = HeatPorts.PERIOD;
            this.needsHeatLevelUpdate |= HeatPorts.heatBoiler(controller.getLevel(), controller, this.createntm$levels);
        }
    }

    @ModifyExpressionValue(method = "updateTemperature", at = @At(value = "INVOKE",
        target = "Lcom/zurrtum/create/api/boiler/BoilerHeater;findHeat(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)F"))
    private float createntm$giveHeat(float heat, @Local(ordinal = 1) BlockPos pos) {
        int level = this.createntm$levels.get(pos.asLong());
        return level > 0 ? level : heat;
    }
}
