package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class ColoredOverlayBlockEntityRenderer<T extends BlockEntity> extends SafeBlockEntityRenderer<T> {

    public ColoredOverlayBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(final T be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        if (!VisualizationManager.supportsVisualization(be.getLevel())) {
            render(this.getOverlayBuffer(be), this.getColor(be, partialTicks), light).renderInto(ms.last(), buffer.getBuffer(SimSheets.solid()));
        }
    }

    protected abstract int getColor(T be, float partialTicks);

    protected abstract SuperByteBuffer getOverlayBuffer(T be);

    public static SuperByteBuffer render(final SuperByteBuffer buffer, final int color, final int light) {
        return buffer.color(color).light(light);
    }
}
