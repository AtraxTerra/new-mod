package dev.simulated_team.simulated.content.display_sources;

import net.minecraft.network.chat.Component;
import java.util.List;
import com.zurrtum.create.content.redstone.displayLink.DisplayLinkContext;
import com.zurrtum.create.content.redstone.displayLink.source.NumericSingleLineDisplaySource;
import com.zurrtum.create.content.redstone.displayLink.target.DisplayTargetStats;
import dev.simulated_team.simulated.content.blocks.lasers.optical_sensor.OpticalSensorBlockEntity;
import dev.simulated_team.simulated.data.SimLang;
import net.minecraft.network.chat.MutableComponent;

public class OpticalSensorDisplaySource extends NumericSingleLineDisplaySource implements SelectableDisplaySource {

    @Override
    protected MutableComponent provideLine(final DisplayLinkContext context, final DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof final OpticalSensorBlockEntity be)) {
            return ZERO.copy();
        }

        switch (context.sourceConfig().getIntOr("OpticalSensorSelection", 0)) {
            case 0 -> {
                return be.hasHit() ? be.getHitBlock().getName() : SimLang.text("No Block Detected").component();
            }
            case 1 -> {
                if (!be.hasHit()) {
                    return SimLang.text("No Block Detected").component();
                }
                final float rayDistance = be.getRayDistance();
                return SimLang.number(rayDistance)
                        .space()
                        .text("block" + (rayDistance != 1 ? "s" : ""))
                        .component();
            }
        }

        return ZERO.copy();
    }

    @Override
    public int getWidth() {
        return 85;
    }

    @Override
    public List<Component> getOptions() {
        return SimLang.translatedOptions("display_source.optical_sensor", "detected_block", "block_distance");
    }

    @Override
    public String getSelectionKey() {
        return "OpticalSensorSelection";
    }

    @Override
    protected String getTranslationKey() {
        return "optical_sensor.data";
    }

    @Override
    public boolean allowsLabeling(final DisplayLinkContext context) {
        return true;
    }
}
