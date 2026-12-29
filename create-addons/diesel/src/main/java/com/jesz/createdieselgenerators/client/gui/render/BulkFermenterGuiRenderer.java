// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.client.gui.render;

import com.jesz.createdieselgenerators.CDGPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.foundation.gui.render.GuiBlockRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BulkFermenterGuiRenderer extends GuiBlockRenderer<BulkFermenterRenderState> {
    private static final float PIVOT_Y = 6 / 16f;
    private static final float PIVOT_Z = 8 / 16f;

    @Override
    protected void renderToTexture(BulkFermenterRenderState state, PoseStack matrices, SubmitNodeCollector queue) {
        matrices.scale(1, 1, -1);
        matrices.mulPose(Axis.XP.rotationDegrees(-15.5f));
        matrices.mulPose(Axis.YP.rotationDegrees(22.5f));
        matrices.translate(-0.5f, -0.2f, -0.5f);
        matrices.scale(1, -1, 1);

        BlockState air = Blocks.AIR.defaultBlockState();
        matrices.pushPose();
        matrices.translate(0, 1, 0);
        matrices.rotateAround(Axis.YP.rotationDegrees(90), 0.5f, 0.5f, 0.5f);
        CachedBuffers.partial(CDGPartialModels.JEI_BULK_FERMENTER, air).submit(matrices, queue);
        matrices.popPose();

        float progress = 1 - AnimationTickHolder.getRenderTime() % 200 / 200;
        for (Direction side : Iterate.horizontalDirections) {
            matrices.pushPose();
            matrices.rotateAround(Axis.YP.rotationDegrees(side.toYRot()), 0.5f, 0.5f, 0.5f);
            matrices.translate(2 / 16f, 0, 0);
            CachedBuffers.partial(CDGPartialModels.BULK_FERMENTER_GAUGE, air).submit(matrices, queue);
            CachedBuffers.partial(AllPartialModels.BOILER_GAUGE_DIAL, air)
                .translate(0, PIVOT_Y, PIVOT_Z)
                .rotateXDegrees(-145 * progress + 90)
                .translate(0, -PIVOT_Y, -PIVOT_Z)
                .submit(matrices, queue);
            matrices.popPose();
        }
    }

    @Override
    protected String getTextureLabel() {
        return "Bulk Fermenter";
    }

    @Override
    public Class<BulkFermenterRenderState> getRenderStateClass() {
        return BulkFermenterRenderState.class;
    }
}
