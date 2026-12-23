package dev.simulated_team.simulated.client.behaviour;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import dev.simulated_team.simulated.data.SimLang;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The range of an optical sensor
 */
public class RangeScrollBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {

    public RangeScrollBehaviour(final SmartBlockEntity be) {
        super(SimLang.translate("optical_sensor.max_length").component(), be, new OpticalSensorRangeValueBox());
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        return new ValueSettingsBoard(this.label, this.behaviour.getMax(), 15, ImmutableList.of(Component.translatable("simulated.unit.length_blocks")),
                new ValueSettingsFormatter(this::formatSettings));
    }

    private MutableComponent formatSettings(final ValueSettings settings) {
        return Component.literal(String.valueOf(Math.max(1, settings.value())));
    }
}
