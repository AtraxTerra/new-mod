package dev.simulated_team.simulated.mixin.extra_kinetics.goggle_tooltips;

import dev.simulated_team.simulated.client.behaviour.KineticTooltips;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import dev.simulated_team.simulated.data.SimLang;
import dev.simulated_team.simulated.util.extra_kinetics.ExtraKinetics;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(KineticTooltipBehaviour.class)
public abstract class KineticTooltipBehaviourMixin {

    @Inject(method = "addToGoggleTooltip", at = @At("RETURN"), cancellable = true)
    public void simulated$addExtraKineticsInfo(final List<Component> tooltip, final boolean isPlayerSneaking, final CallbackInfoReturnable<Boolean> cir) {
            if (((KineticTooltipBehaviour<?>) (Object) this).blockEntity instanceof final ExtraKinetics ek) {
                final KineticBlockEntity extraKinetics = ek.getExtraKinetics();
                if (extraKinetics instanceof final ExtraKinetics.ExtraKineticsBlockEntity ekb) {
                    final ArrayList<Component> extraKineticsTooltips = new ArrayList<>();
                    final boolean applied = KineticTooltips.goggles(extraKinetics, extraKineticsTooltips, isPlayerSneaking);

                    if (applied) {
                        if (cir.getReturnValue()) {
                            tooltip.add(Component.empty());
                        }

                        SimLang.translate("extra_kinetics.information", SimLang.builder().add(ekb.getKey()).style(ChatFormatting.AQUA)).style(ChatFormatting.WHITE)
                                .forGoggles(tooltip);

                        tooltip.addAll(extraKineticsTooltips);
                        cir.setReturnValue(true);
                    }
                }
            }
    }
}
