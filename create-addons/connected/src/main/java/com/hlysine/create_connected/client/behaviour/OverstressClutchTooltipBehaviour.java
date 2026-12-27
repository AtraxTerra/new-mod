package com.hlysine.create_connected.client.behaviour;

import com.hlysine.create_connected.ConnectedLang;
import com.hlysine.create_connected.client.ConnectedClientLang;
import com.hlysine.create_connected.content.overstressclutch.OverstressClutchBlock;
import com.hlysine.create_connected.content.overstressclutch.OverstressClutchBlockEntity;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.item.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public class OverstressClutchTooltipBehaviour extends KineticTooltipBehaviour<OverstressClutchBlockEntity> {

    public OverstressClutchTooltipBehaviour(OverstressClutchBlockEntity be) {
        super(be);
    }

    @Override
    public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToTooltip(tooltip, isPlayerSneaking);
        if (blockEntity.getBlockState().getValue(OverstressClutchBlock.STATE) != OverstressClutchBlock.ClutchState.UNCOUPLED)
            return added;

        ConnectedClientLang.translate("gui.overstress_clutch.uncoupled")
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip);
        Component hint = ConnectedLang.translateDirect("gui.overstress_clutch.uncoupled_explanation");
        for (Component line : TooltipHelper.cutTextComponent(hint, FontHelper.Palette.GRAY_AND_WHITE))
            ConnectedClientLang.builder().add(line.copy()).forGoggles(tooltip);
        return true;
    }
}
