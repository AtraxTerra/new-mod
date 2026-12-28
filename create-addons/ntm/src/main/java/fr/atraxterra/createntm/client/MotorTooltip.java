package fr.atraxterra.createntm.client;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.GeneratingKineticTooltipBehaviour;
import fr.atraxterra.createntm.energy.ElectricMotorBlockEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class MotorTooltip extends GeneratingKineticTooltipBehaviour<ElectricMotorBlockEntity> {
    public MotorTooltip(ElectricMotorBlockEntity motor) {
        super(motor);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        ElectricMotorBlockEntity motor = this.blockEntity;
        if (motor.isRunning()) {
            ElectricLines.add(tooltip, Component.translatable("create_ntm.goggles.draws", ElectricLines.number(motor.getDraw())), ChatFormatting.AQUA, motor);
        } else {
            String why = motor.getLevel().hasNeighborSignal(motor.getBlockPos()) ? "create_ntm.goggles.stopped" : "create_ntm.goggles.waits";
            ElectricLines.add(tooltip, Component.translatable(why), ChatFormatting.GOLD, motor);
        }
        return true;
    }
}
