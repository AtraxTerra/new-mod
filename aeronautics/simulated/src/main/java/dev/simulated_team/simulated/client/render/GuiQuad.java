package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fc;

/**
 * A textured rectangle with a color per corner: top left, bottom left, bottom right, top right
 */
record GuiQuad(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2fc pose,
               float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1,
               int topLeft, int bottomLeft, int bottomRight, int topRight,
               @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements GuiElementRenderState {

    @Override
    public void buildVertices(final VertexConsumer consumer) {
        consumer.addVertexWith2DPose(this.pose, this.x0, this.y0).setUv(this.u0, this.v0).setColor(this.topLeft);
        consumer.addVertexWith2DPose(this.pose, this.x0, this.y1).setUv(this.u0, this.v1).setColor(this.bottomLeft);
        consumer.addVertexWith2DPose(this.pose, this.x1, this.y1).setUv(this.u1, this.v1).setColor(this.bottomRight);
        consumer.addVertexWith2DPose(this.pose, this.x1, this.y0).setUv(this.u1, this.v0).setColor(this.topRight);
    }
}
