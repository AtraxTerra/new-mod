package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Drawing in screens
 */
public final class SimGui {

    private SimGui() {
    }

    /**
     * Colors without alpha are opaque
     */
    private static int opaque(final int color) {
        return (color & 0xFC000000) == 0 ? color | 0xFF000000 : color;
    }

    public static void text(final GuiGraphicsExtractor graphics, final Font font, @Nullable final String text, final int x, final int y, final int color, final boolean shadow) {
        graphics.text(font, text, x, y, opaque(color), shadow);
    }

    public static void text(final GuiGraphicsExtractor graphics, final Font font, final Component text, final int x, final int y, final int color, final boolean shadow) {
        graphics.text(font, text, x, y, opaque(color), shadow);
    }

    public static void text(final GuiGraphicsExtractor graphics, final Font font, final FormattedCharSequence text, final int x, final int y, final int color, final boolean shadow) {
        graphics.text(font, text, x, y, opaque(color), shadow);
    }

    public static void text(final GuiGraphicsExtractor graphics, final Font font, final Component text, final int x, final int y, final int color) {
        text(graphics, font, text, x, y, color, true);
    }

    public static void centeredText(final GuiGraphicsExtractor graphics, final Font font, final String text, final int x, final int y, final int color) {
        graphics.centeredText(font, text, x, y, opaque(color));
    }

    public static void centeredText(final GuiGraphicsExtractor graphics, final Font font, final Component text, final int x, final int y, final int color) {
        graphics.centeredText(font, text, x, y, opaque(color));
    }

    public static void tooltip(final GuiGraphicsExtractor graphics, final Font font, final List<Component> lines, final int x, final int y) {
        graphics.setComponentTooltipForNextFrame(font, lines, x, y);
    }

    public static void blit(final GuiGraphicsExtractor graphics, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int textureWidth, final int textureHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }

    public static void blit(final GuiGraphicsExtractor graphics, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height) {
        blit(graphics, texture, x, y, u, v, width, height, 256, 256);
    }

    public static void blit(final GuiGraphicsExtractor graphics, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int textureWidth, final int textureHeight, final int color) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight, color);
    }

    /**
     * Draws a rectangle with a color per corner: top left, bottom left, bottom right, top right
     */
    public static void quad(final GuiGraphicsExtractor graphics, final Identifier texture, final float x0, final float y0, final float x1, final float y1, final float u0, final float v0, final float u1, final float v1, final int topLeft, final int bottomLeft, final int bottomRight, final int topRight) {
        final AbstractTexture loaded = Minecraft.getInstance().getTextureManager().getTexture(texture);
        quad(graphics, loaded.getTextureView(), loaded.getSampler(), x0, y0, x1, y1, u0, v0, u1, v1, topLeft, bottomLeft, bottomRight, topRight);
    }

    public static void quad(final GuiGraphicsExtractor graphics, final GpuTextureView texture, final GpuSampler sampler, final float x0, final float y0, final float x1, final float y1, final float u0, final float v0, final float u1, final float v1, final int topLeft, final int bottomLeft, final int bottomRight, final int topRight) {
        final Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        final ScreenRectangle scissor = graphics.peekScissorStack();
        final int left = (int) Math.floor(Math.min(x0, x1));
        final int top = (int) Math.floor(Math.min(y0, y1));

        graphics.submitGuiElementRenderState(new GuiQuad(RenderPipelines.GUI_TEXTURED, TextureSetup.singleTexture(texture, sampler), pose,
                x0, y0, x1, y1, u0, v0, u1, v1, topLeft, bottomLeft, bottomRight, topRight, scissor,
                bounds(left, top, (int) Math.ceil(Math.max(x0, x1)), (int) Math.ceil(Math.max(y0, y1)), pose, scissor)));
    }

    private static @Nullable ScreenRectangle bounds(final int x0, final int y0, final int x1, final int y1, final Matrix3x2f pose, @Nullable final ScreenRectangle scissor) {
        final ScreenRectangle bounds = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformMaxBounds(pose);
        return scissor != null ? scissor.intersection(bounds) : bounds;
    }

    /**
     * Draws in three dimensions, in the coordinates of the screen. What is outside the given area is cut.
     */
    public static void geometry(final GuiGraphicsExtractor graphics, final int x0, final int y0, final int x1, final int y1, final BiConsumer<PoseStack, MultiBufferSource> drawer) {
        final RecordedGeometry geometry = new RecordedGeometry();
        final PoseStack ms = new PoseStack();
        ms.translate(-x0, -y0, 0.0F);
        drawer.accept(ms, geometry);

        final Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        final ScreenRectangle scissor = graphics.peekScissorStack();
        graphics.submitPictureInPictureRenderState(new GuiGeometryRenderState(geometry, pose, x0, y0, x1, y1, scissor, bounds(x0, y0, x1, y1, pose, scissor)));
    }

    /**
     * Draws a block standing upright on the screen
     */
    public static void block(final PoseStack ms, final MultiBufferSource buffer, final BlockState state) {
        ms.pushPose();
        ms.scale(1.0F, -1.0F, 1.0F);
        CachedBuffers.block(state).light(LightCoordsUtil.FULL_BRIGHT).renderInto(ms.last(), buffer.getBuffer(SimSheets.cutout()));
        ms.popPose();
    }

    public static void partial(final PoseStack ms, final MultiBufferSource buffer, final PartialModel model) {
        ms.pushPose();
        ms.scale(1.0F, -1.0F, 1.0F);
        CachedBuffers.partial(model, Blocks.AIR.defaultBlockState()).light(LightCoordsUtil.FULL_BRIGHT).renderInto(ms.last(), buffer.getBuffer(SimSheets.cutout()));
        ms.popPose();
    }
}
