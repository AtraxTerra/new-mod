package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.client.content.redstone.displayLink.source.SingleLineDisplaySourceRender;
import com.zurrtum.create.client.foundation.gui.ModularGuiLineBuilder;
import com.zurrtum.create.content.redstone.displayLink.DisplayLinkContext;
import dev.simulated_team.simulated.content.display_sources.SelectableDisplaySource;

public class SelectableDisplaySourceRender extends SingleLineDisplaySourceRender {

    public static void attach(final DisplaySource source) {
        source.attachRender = source instanceof SelectableDisplaySource ? new SelectableDisplaySourceRender() : new SingleLineDisplaySourceRender();
    }

    @Override
    public void initConfigurationWidgets(final DisplaySource source, final DisplayLinkContext context, final ModularGuiLineBuilder builder, final boolean isFirstLine) {
        super.initConfigurationWidgets(source, context, builder, isFirstLine);

        if (!isFirstLine && source instanceof final SelectableDisplaySource selectable) {
            builder.addSelectionScrollInput(0, selectable.getWidth(), (input, label) -> input.forOptions(selectable.getOptions()), selectable.getSelectionKey());
        }
    }
}
