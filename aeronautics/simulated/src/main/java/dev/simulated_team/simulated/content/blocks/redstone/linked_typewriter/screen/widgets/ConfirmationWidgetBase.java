package dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.screen.widgets;

import net.minecraft.client.input.MouseButtonEvent;
import dev.simulated_team.simulated.client.render.SimGui;
import com.zurrtum.create.client.foundation.gui.widget.IconButton;
import com.zurrtum.create.client.catnip.gui.element.ScreenElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

public class ConfirmationWidgetBase extends IconButton {

    public boolean confirmation;
    public MutableComponent message;

    public ConfirmationWidgetBase(final int x, final int y, final ScreenElement icon) {
        super(x, y, icon);
    }

    public <T extends ConfirmationWidgetBase> T withMessage(final MutableComponent component) {
        this.message = component;
        return (T) this;
    }

    @Override
    public void doRender(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float partialTicks) {
        super.doRender(graphics, mouseX, mouseY, partialTicks);

        if (this.isHovered && this.visible && this.active && this.confirmation) {
            this.renderHoveredText(graphics, mouseX, mouseY);
        }
    }

    public void renderHoveredText(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY) {
        SimGui.tooltip(graphics, Minecraft.getInstance().font, List.of(this.message.withColor(0xff0000)), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubled) {
        if (!this.isMouseOver(event.x(), event.y())) {
            this.confirmation = false;
        }

        return super.mouseClicked(event, doubled);
    }

    @Override
    public void onClick(final MouseButtonEvent event, final boolean doubled) {
        if (this.confirmation) {
            this.runCallback(event.x(), event.y());
            this.confirmation = false;
        } else {
            this.confirmation = true;
        }
    }
}
