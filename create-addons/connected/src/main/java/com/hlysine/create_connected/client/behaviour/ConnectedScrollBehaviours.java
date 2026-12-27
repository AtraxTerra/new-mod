package com.hlysine.create_connected.client.behaviour;

import com.google.common.collect.ImmutableList;
import com.hlysine.create_connected.ConnectedLang;
import com.hlysine.create_connected.client.ConnectedClientLang;
import com.hlysine.create_connected.content.kineticbridge.StressImpactScrollValueBehaviour;
import com.zurrtum.create.client.catnip.lang.LangBuilder;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;
import java.util.function.Function;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;

/**
 * How the values which can be set on a block are shown. What they do is in the behaviours of the server.
 */
public final class ConnectedScrollBehaviours {

    private ConnectedScrollBehaviours() {
    }

    private static final class Board extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {
        private final int maxValue;
        private final int milestones;
        private final List<Component> rows;
        private final Function<ValueSettings, MutableComponent> settings;

        private Board(Component label, SmartBlockEntity be, ValueBoxTransform slot, Function<Integer, String> value,
                      int maxValue, int milestones, List<Component> rows, Function<ValueSettings, MutableComponent> settings) {
            super(label, be, slot);
            withFormatter(value);
            this.maxValue = maxValue;
            this.milestones = milestones;
            this.rows = rows;
            this.settings = settings;
        }

        @Override
        public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
            return new ValueSettingsBoard(label, maxValue, milestones, rows, new ValueSettingsFormatter(settings));
        }
    }

    public static ScrollValueBehaviour<?, ?> centrifugalClutch(SmartBlockEntity be) {
        return new Board(ConnectedLang.translateDirect("centrifugal_clutch.speed_threshold"), be, new ClutchValueBox(),
                value -> String.valueOf(Math.abs(value)),
                256, 32,
                ImmutableList.of(ConnectedLang.translateDirect("centrifugal_clutch.max_speed"), ConnectedLang.translateDirect("centrifugal_clutch.min_speed")),
                settings -> CreateLang.text(settings.row() == 0 ? "≤" : "≥")
                        .add(CreateLang.number(Math.max(1, Math.abs(settings.value()))))
                        .component());
    }

    public static ScrollValueBehaviour<?, ?> overstressClutch(SmartBlockEntity be) {
        return new Board(ConnectedLang.translateDirect("overstress_clutch.uncouple_delay"), be,
                new CenteredSideValueBoxTransform((state, side) -> state.getValue(AXIS) != side.getAxis()),
                ConnectedScrollBehaviours::formatDelay,
                60, 10,
                CreateLang.translatedOptions("generic.unit", "ticks", "seconds", "minutes"),
                settings -> {
                    int value = Math.max(1, settings.value());
                    return Component.literal(switch (settings.row()) {
                        case 0 -> value + "t";
                        case 1 -> "0:" + (value < 10 ? "0" : "") + value;
                        default -> value + ":00";
                    });
                });
    }

    private static String formatDelay(int value) {
        if (value < 60)
            return value + "t";
        if (value < 20 * 60)
            return (value / 20) + "s";
        return (value / 20 / 60) + "m";
    }

    public static ScrollValueBehaviour<?, ?> kineticBridge(SmartBlockEntity be) {
        return new Board(ConnectedLang.translateDirect("kinetic_bridge.stress_impact"), be, new KineticBatteryValueBox(8),
                value -> formatImpact(value).string(),
                160, 10,
                ImmutableList.of(ConnectedLang.translateDirect("kinetic_bridge.stress_impact_short")),
                settings -> formatImpact(settings.value()).component());
    }

    private static LangBuilder formatImpact(int value) {
        return ConnectedClientLang.number(Math.max(0, StressImpactScrollValueBehaviour.convertValue(value))).text("x");
    }
}
