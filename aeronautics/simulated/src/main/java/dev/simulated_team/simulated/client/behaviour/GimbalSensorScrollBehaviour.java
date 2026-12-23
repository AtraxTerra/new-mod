package dev.simulated_team.simulated.client.behaviour;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import dev.simulated_team.simulated.content.blocks.gimbal_sensor.GimbalSensorBlockEntity;
import dev.simulated_team.simulated.content.blocks.gimbal_sensor.GimbalSensorScrollValueBehaviour;
import dev.simulated_team.simulated.data.SimLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public class GimbalSensorScrollBehaviour extends ScrollValueBehaviour<GimbalSensorBlockEntity, GimbalSensorScrollValueBehaviour> {

    public GimbalSensorScrollBehaviour(final GimbalSensorBlockEntity be) {
        super(Component.translatable("create.kinetics.valve_handle.rotated_angle"), be, new GimbalSensorValueBox(be));
        this.withFormatter(v -> Math.abs(v) + Component.translatable("create.generic.unit.degrees").getString());
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        final ImmutableList<Component> rows = ImmutableList.of(
                Component.literal("\u27f3").withStyle(ChatFormatting.BOLD),
                Component.literal("\u27f2").withStyle(ChatFormatting.BOLD));
        return new ValueSettingsBoard(this.label, 90, 15, rows, new ValueSettingsFormatter(this::formatSettings));
    }

    private MutableComponent formatSettings(final ValueSettings settings) {
        return SimLang.number(Math.max(0, Math.abs(settings.value())))
                .add(Component.translatable("create.generic.unit.degrees"))
                .component();
    }
}
