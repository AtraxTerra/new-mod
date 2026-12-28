package fr.atraxterra.createntm.client;

import com.hbm.api.redstoneoverradio.RadioValueProvider;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.client.content.redstone.displayLink.source.SingleLineDisplaySourceRender;
import com.zurrtum.create.client.foundation.gui.ModularGuiLineBuilder;
import com.zurrtum.create.content.redstone.displayLink.DisplayLinkContext;
import fr.atraxterra.createntm.display.ReadingsDisplaySource;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

/** The settings of a display link on a machine of NTM: which reading, and a text before it. */
public class ReadingsDisplaySourceRender extends SingleLineDisplaySourceRender {
    @Override
    public void initConfigurationWidgets(DisplaySource source, DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (!isFirstLine) {
            this.addLabelingTextBox(builder);
            return;
        }
        List<Component> options = new ArrayList<>();
        options.add(Component.translatable("create_ntm.reading.all"));
        RadioValueProvider machine = ReadingsDisplaySource.at(context.level(), context.getSourcePos());
        if (machine != null) {
            ReadingsDisplaySource.names(machine).forEach(name -> options.add(ReadingsDisplaySource.title(name)));
        }
        builder.addSelectionScrollInput(0, 137, (input, label) -> input.forOptions(options).titled(Component.translatable("create_ntm.reading.choice")),
            ReadingsDisplaySource.CHOICE);
    }
}
