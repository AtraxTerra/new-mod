package fr.atraxterra.createntm.client;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import fr.atraxterra.createntm.energy.AlternatorBlockEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class AlternatorTooltip extends KineticTooltipBehaviour<AlternatorBlockEntity> {
    public AlternatorTooltip(AlternatorBlockEntity alternator) {
        super(alternator);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        ElectricLines.add(tooltip, Component.translatable("create_ntm.goggles.makes", ElectricLines.number(this.blockEntity.getOutput())), ChatFormatting.AQUA,
            this.blockEntity);
        return true;
    }
}
