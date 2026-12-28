package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.content.processing.basin.BasinBlockEntity;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import fr.atraxterra.createntm.heat.HeatPorts;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A basin over a heater of NTM. */
@Mixin(BasinBlockEntity.class)
public abstract class BasinBlockEntityMixin {
    @Unique
    private HeatLevel createntm$felt = HeatLevel.NONE;

    /** A burner of Create tells its basin that it was lit. A heater of NTM does not: the basin feels it by itself. */
    @Inject(method = "lazyTick", at = @At("HEAD"))
    private void createntm$feelHeat(CallbackInfo ci) {
        BasinBlockEntity basin = (BasinBlockEntity) (Object) this;
        if (!basin.getLevel().isClientSide()) {
            HeatLevel now = HeatPorts.ofBasin(basin.getLevel(), basin.getBlockPos().below());
            if (now != this.createntm$felt) {
                this.createntm$felt = now;
                basin.notifyChangeOfContents();
            }
        }
    }

    @WrapOperation(method = "getHeatLevel", at = @At(value = "INVOKE",
        target = "Lcom/zurrtum/create/content/processing/basin/BasinBlockEntity;getHeatLevelOf(Lnet/minecraft/world/level/block/state/BlockState;)Lcom/zurrtum/create/content/processing/burner/BlazeBurnerBlock$HeatLevel;"))
    private HeatLevel createntm$heat(BlockState under, Operation<HeatLevel> original) {
        HeatLevel heat = original.call(under);
        BasinBlockEntity basin = (BasinBlockEntity) (Object) this;
        return heat == HeatLevel.NONE ? HeatPorts.ofBasin(basin.getLevel(), basin.getBlockPos().below()) : heat;
    }
}
