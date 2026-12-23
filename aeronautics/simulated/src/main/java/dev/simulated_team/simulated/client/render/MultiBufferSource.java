package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Takes the geometry of renderers that draw while they read the game, see {@link RecordedGeometry}
 */
public interface MultiBufferSource {

    VertexConsumer getBuffer(RenderType type);

    void item(ItemStack stack, ItemDisplayContext context, int light, int overlay, PoseStack ms, @Nullable Level level);

    /**
     * @param outline the colour of the outline, 0 for none
     */
    void text(FormattedCharSequence text, float x, float y, int color, boolean shadow, PoseStack ms, Font.DisplayMode mode, int background, int light, int outline);

    /**
     * Anything else that can be submitted
     */
    void submit(PoseStack ms, Submission submission);
}
