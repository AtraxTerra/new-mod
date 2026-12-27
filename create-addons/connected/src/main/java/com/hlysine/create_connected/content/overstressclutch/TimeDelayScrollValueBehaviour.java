package com.hlysine.create_connected.content.overstressclutch;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.world.entity.player.Player;

/**
 * A delay in ticks, set in ticks, seconds or minutes.
 */
public class TimeDelayScrollValueBehaviour extends ServerScrollValueBehaviour {

    public TimeDelayScrollValueBehaviour(SmartBlockEntity be) {
        super(be);
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int multiplier = switch (valueSetting.row()) {
            case 0 -> 1;
            case 1 -> 20;
            default -> 60 * 20;
        };
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue(Math.max(1, valueSetting.value()) * multiplier);
    }

    @Override
    public ValueSettings getValueSettings() {
        if (value > 60 * 20)
            return new ValueSettings(2, value / (60 * 20));
        if (value > 60)
            return new ValueSettings(1, value / 20);
        return new ValueSettings(0, value);
    }

    @Override
    public String getClipboardKey() {
        return "Timings";
    }
}
