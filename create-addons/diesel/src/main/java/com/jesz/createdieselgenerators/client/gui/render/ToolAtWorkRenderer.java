// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.client.gui.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;

public class ToolAtWorkRenderer extends PictureInPictureRenderer<ToolAtWorkRenderState> {
    private final ItemStackRenderState item = new ItemStackRenderState();

    @Override
    protected void renderToTexture(ToolAtWorkRenderState state, PoseStack matrices, SubmitNodeCollector queue) {
        matrices.translate(0, -0.5f, 0);
        matrices.scale(1, -1, -1);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_FLAT);
        minecraft.getItemModelResolver().updateForTopItem(item, state.tool(), ItemDisplayContext.GUI, null, null, 0);
        item.submit(matrices, queue, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
    }

    @Override
    protected String getTextureLabel() {
        return "Tool at work";
    }

    @Override
    public Class<ToolAtWorkRenderState> getRenderStateClass() {
        return ToolAtWorkRenderState.class;
    }
}
