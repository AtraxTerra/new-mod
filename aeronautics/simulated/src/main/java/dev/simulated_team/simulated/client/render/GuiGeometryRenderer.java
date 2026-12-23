package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

public class GuiGeometryRenderer extends PictureInPictureRenderer<GuiGeometryRenderState> {

    @Override
    public Class<GuiGeometryRenderState> getRenderStateClass() {
        return GuiGeometryRenderState.class;
    }

    @Override
    protected void renderToTexture(final GuiGeometryRenderState state, final PoseStack ms, final SubmitNodeCollector collector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
        ms.translate(-(state.x1() - state.x0()) / 2.0F, 0.0F, 0.0F);
        // the depth of the screens of this project grows towards the player
        ms.scale(1.0F, 1.0F, -1.0F);
        state.geometry().submit(ms, collector);
    }

    @Override
    protected float getTranslateY(final int height, final int guiScale) {
        return 0.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "simulated geometry";
    }
}
