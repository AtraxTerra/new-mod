package com.hlysine.create_connected.client;

import com.hlysine.create_connected.ConnectedLang;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.client.content.redstone.displayLink.source.SingleLineDisplaySourceRender;
import com.zurrtum.create.client.foundation.gui.ModularGuiLineBuilder;
import com.zurrtum.create.content.redstone.displayLink.DisplayLinkContext;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.Stream;

/**
 * How a display link writes the charge of a battery: a number, a percentage or a bar.
 */
public class KineticBatteryDisplaySourceRender extends SingleLineDisplaySourceRender {
    @Override
    public void initConfigurationWidgets(DisplaySource source, DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        super.initConfigurationWidgets(source, context, builder, isFirstLine);
        if (isFirstLine)
            return;
        List<Component> options = Stream.of("number", "percentage", "progress_bar")
                .<Component>map(mode -> ConnectedLang.translateDirect("display_source.kinetic_battery." + mode))
                .toList();
        builder.addSelectionScrollInput(0, 120,
                (input, label) -> input.forOptions(options).titled(ConnectedLang.translateDirect("display_source.kinetic_battery.display")),
                "Mode");
    }
}
