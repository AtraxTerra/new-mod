package com.minecolonies.core.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

/**
 * Draws the short text lines of graves and signs.
 */
final class SignText
{
    private static final int MAX_LENGTH = 20;
    private static final int COLOR      = 0xffdcdcdc;

    private SignText()
    {
    }

    /**
     * Draws a line centered on x.
     */
    static void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int light, final String text, final float y)
    {
        final FormattedCharSequence line = FormattedCharSequence.forward(text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) : text, Style.EMPTY);
        collector.submitText(poseStack, -Minecraft.getInstance().font.width(line) / 2, y, line, false, Font.DisplayMode.NORMAL, light, COLOR, 0, 0);
    }
}
