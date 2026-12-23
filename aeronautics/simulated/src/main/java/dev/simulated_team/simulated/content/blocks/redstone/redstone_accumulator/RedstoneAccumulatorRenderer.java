package dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator;

import dev.simulated_team.simulated.index.SimRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.client.render.SmartBlockEntityRenderer;
import dev.simulated_team.simulated.index.SimPartialModels;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import dev.simulated_team.simulated.client.render.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public class RedstoneAccumulatorRenderer extends SmartBlockEntityRenderer<RedstoneAccumulatorBlockEntity> {
    public RedstoneAccumulatorRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final RedstoneAccumulatorBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        final SuperByteBuffer render = CachedBuffers.partial(SimPartialModels.REDSTONE_ACCUMULATOR_DIODE, be.getBlockState())
                .color(255, 255, 255, this.getLitAmount(be, partialTicks));

        final Direction facing = be.getBlockState().getValue(RedstoneAccumulatorBlock.FACING);
        render.light(light);
        render.translate(0.5, 0, 0.5);
        render.rotateYDegrees(AngleHelper.horizontalAngle(facing));
        render.renderInto(ms.last(), buffer.getBuffer(SimRenderTypes.diode()));
    }

    private int getLitAmount(final RedstoneAccumulatorBlockEntity be, final float partialTicks) {
        float state = be.lerpedState.getValue(partialTicks);
        // ^1.5 is for gamma correction, otherwise dark change is too quick and light change is barely noticeable
        state = 1 - (float) Math.pow(state / 15F, 1.5);
        return (int)Mth.clamp(state * 255, 0, 255);
    }
}
