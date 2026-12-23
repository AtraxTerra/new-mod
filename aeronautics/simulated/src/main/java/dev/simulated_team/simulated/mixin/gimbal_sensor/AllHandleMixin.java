package dev.simulated_team.simulated.mixin.gimbal_sensor;

import com.zurrtum.create.AllHandle;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettingsHandleBehaviour;
import com.zurrtum.create.infrastructure.packet.c2s.ValueSettingsPacket;
import dev.simulated_team.simulated.api.SidedValueSettings;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AllHandle.class)
public class AllHandleMixin {

    @Inject(method = "handleValueSettings", at = @At("HEAD"))
    private static void simulated$setSide(final ServerPlayer player, final ValueSettingsHandleBehaviour handle, final ValueSettingsPacket packet, final CallbackInfoReturnable<Boolean> cir) {
        if (handle instanceof final SidedValueSettings sided) {
            sided.setSettingsSide(packet.side());
        }
    }
}
