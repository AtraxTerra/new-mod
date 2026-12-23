package dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.function.Supplier;

/**
 * The volume of gas a block makes, set in steps
 */
public class HotAirBurnerValueBehaviour extends ServerScrollValueBehaviour {

    private final Supplier<Integer> minSupplier, maxSupplier;

    public HotAirBurnerValueBehaviour(final SmartBlockEntity be, final int initial, final Supplier<Integer> min, final Supplier<Integer> max) {
        super(be);
        this.minSupplier = min;
        this.maxSupplier = max;
        this.value = initial;
        this.between(min.get(), max.get());
    }

    public int getInterval() {
        return Math.max(1, (this.maxSupplier.get() - this.minSupplier.get() + 250) / 500 * 5);
    }

    @Override
    public int getMax() {
        return this.maxSupplier.get();
    }

    /**
     * @param step a position on the value board
     * @return the volume it stands for
     */
    public int getValueAt(final int step) {
        return Mth.clamp(step * this.getInterval(), this.minSupplier.get(), this.maxSupplier.get());
    }

    @Override
    public ValueSettings getValueSettings() {
        return new ValueSettings(0, this.value / this.getInterval());
    }

    @Override
    public void setValueSettings(final Player player, final ValueSettings valueSetting, final boolean ctrlDown) {
        if (!valueSetting.equals(this.getValueSettings())) {
            this.playFeedbackSound(this);
        }

        this.setValue(this.getValueAt(valueSetting.value()));
    }

    @Override
    public void setValue(final int value) {
        this.between(this.minSupplier.get(), this.maxSupplier.get());
        super.setValue(value);
    }

    @Override
    public String getClipboardKey() {
        return "Hot Air";
    }
}
