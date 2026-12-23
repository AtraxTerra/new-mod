package dev.simulated_team.simulated.client.behaviour;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import dev.simulated_team.simulated.data.SimLang;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public class VelocitySensorScrollBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {

    public VelocitySensorScrollBehaviour(final SmartBlockEntity be) {
        super(SimLang.translate("velocity_sensor.description").component(), be, new VelocitySensorValueBox());
        this.withFormatter(value -> value + " m/s");
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        final ImmutableList<Component> rows = ImmutableList.of(
                SimLang.translate("velocity_sensor.selection.away").component(),
                SimLang.translate("velocity_sensor.selection.towards").component()
        );
        return new ValueSettingsBoard(this.label, this.behaviour.getMax(), 10, rows,
                new ValueSettingsFormatter(settings -> SimLang.number(settings.value()).component().append(" m/s")));
    }
}
