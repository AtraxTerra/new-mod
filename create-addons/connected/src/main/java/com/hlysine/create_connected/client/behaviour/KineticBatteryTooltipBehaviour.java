package com.hlysine.create_connected.client.behaviour;

import com.hlysine.create_connected.ConnectedLang;
import com.hlysine.create_connected.client.ConnectedClientLang;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlock;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlockEntity;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlockItem;
import com.zurrtum.create.client.catnip.lang.LangBuilder;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.GeneratingKineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class KineticBatteryTooltipBehaviour extends GeneratingKineticTooltipBehaviour<KineticBatteryBlockEntity> {

    public KineticBatteryTooltipBehaviour(KineticBatteryBlockEntity be) {
        super(be);
    }

    private static String status(BlockState state) {
        boolean complete = KineticBatteryBlock.isCurrentStageComplete(state);
        if (KineticBatteryBlock.isDischarging(state))
            return complete ? "battery.status.empty" : "battery.status.discharging";
        return complete ? "battery.status.full" : "battery.status.charging";
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        double level = blockEntity.getBatteryLevel();
        BlockState state = blockEntity.getBlockState();

        ConnectedClientLang.translate("battery.status", ConnectedLang.translateDirect(status(state)).withStyle(ChatFormatting.GREEN))
                .forGoggles(tooltip);
        ConnectedClientLang.builder().add(ConnectedLang.translateDirect("battery.charge")
                        .withStyle(ChatFormatting.GRAY)
                        .append(" ")
                        .append(KineticBatteryBlockItem.barComponent(KineticBatteryBlockEntity.getCrudeBatteryLevel(level, 20), 20)))
                .forGoggles(tooltip);
        ConnectedClientLang.number(level / 3600 / 20)
                .style(ChatFormatting.BLUE)
                .add(ConnectedClientLang.text(" / ").style(ChatFormatting.GRAY))
                .add(ConnectedClientLang.number(KineticBatteryBlockEntity.getMaxBatteryLevel() / 3600 / 20)
                        .space()
                        .add(ConnectedClientLang.translate("generic.unit.su_hours"))
                        .style(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 1);

        if (KineticBatteryBlock.isDischarging(state) && level > 0) {
            ConnectedClientLang.translate("battery.consumption")
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip);
            LangBuilder consumption = CreateLang.number(blockEntity.getConsumedStress())
                    .translate("generic.unit.stress")
                    .style(ChatFormatting.BLUE);
            if (blockEntity.getNetworkStress() == 0 && blockEntity.getConsumedStress() > 0)
                consumption.space().add(ConnectedClientLang.translate("battery.powering_belts").style(ChatFormatting.DARK_GRAY));
            consumption.forGoggles(tooltip, 1);
        }

        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
