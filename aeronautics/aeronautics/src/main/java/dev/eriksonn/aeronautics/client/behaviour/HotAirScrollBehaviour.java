package dev.eriksonn.aeronautics.client.behaviour;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner.HotAirBurnerValueBehaviour;
import dev.eriksonn.aeronautics.data.AeroLang;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public class HotAirScrollBehaviour extends ScrollValueBehaviour<SmartBlockEntity, HotAirBurnerValueBehaviour> {

    public HotAirScrollBehaviour(final SmartBlockEntity be, final ValueBoxTransform slot) {
        super(AeroLang.translate("scroll_option.hot_air_amount").component(), be, slot);
        this.withFormatter("%s m\u00b3"::formatted);
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        return new ValueSettingsBoard(this.label, this.behaviour.getMax() / this.behaviour.getInterval(), 10,
                ImmutableList.of(AeroLang.translate("generic.hot_air").component()), new ValueSettingsFormatter(this::format));
    }

    private MutableComponent format(final ValueSettings settings) {
        return AeroLang.translate("unit.meter_cubed", this.behaviour.getValueAt(settings.value())).component();
    }
}
