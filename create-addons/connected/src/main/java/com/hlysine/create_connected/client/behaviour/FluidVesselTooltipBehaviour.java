package com.hlysine.create_connected.client.behaviour;

import com.hlysine.create_connected.content.fluidvessel.FluidVesselBlockEntity;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.FluidTankTooltipBehaviour;
import com.zurrtum.create.content.fluids.tank.BoilerData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public class FluidVesselTooltipBehaviour extends FluidTankTooltipBehaviour {
    public FluidVesselTooltipBehaviour(FluidVesselBlockEntity be) {
        super(be);
    }

    /**
     * Also tells the highest level the config allows, on the line of the level.
     */
    @Override
    public boolean addBoilerDataTooltip(BoilerData data, List<Component> tooltip, int boilerSize) {
        int statusLine = tooltip.size();
        if (!super.addBoilerDataTooltip(data, tooltip, boilerSize))
            return false;
        if (data instanceof com.hlysine.create_connected.content.fluidvessel.BoilerData vessel && vessel.getConfigLevelCap() < 18) {
            tooltip.set(statusLine, tooltip.get(statusLine).copy()
                    .append(Component.literal(" / " + vessel.getConfigLevelCap()).withStyle(ChatFormatting.GRAY)));
        }
        return true;
    }
}
