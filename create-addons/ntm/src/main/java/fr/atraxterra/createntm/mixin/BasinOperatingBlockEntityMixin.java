package fr.atraxterra.createntm.mixin;

import com.zurrtum.create.content.processing.basin.BasinBlockEntity;
import com.zurrtum.create.content.processing.basin.BasinOperatingBlockEntity;
import com.zurrtum.create.content.processing.basin.BasinRecipe;
import fr.atraxterra.createntm.heat.HeatPorts;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The heat a recipe took from a heater of NTM. */
@Mixin(BasinOperatingBlockEntity.class)
public abstract class BasinOperatingBlockEntityMixin {
    @Shadow
    protected Recipe<?> currentRecipe;

    @Inject(method = "applyBasinRecipe", at = @At(value = "INVOKE",
        target = "Lcom/zurrtum/create/content/processing/basin/BasinOperatingBlockEntity;getProcessedRecipeTrigger()Ljava/util/Optional;"))
    private void createntm$spendHeat(CallbackInfo ci, @Local BasinBlockEntity basin) {
        if (this.currentRecipe instanceof BasinRecipe recipe) {
            HeatPorts.spend(basin.getLevel(), basin.getBlockPos().below(), recipe.heat());
        }
    }
}
