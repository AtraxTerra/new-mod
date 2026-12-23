package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.content.kinetics.base.IRotate;
import com.zurrtum.create.content.kinetics.transmission.SplitShaftBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public class SplitShaftRenderer extends KineticBlockEntityRenderer<SplitShaftBlockEntity> {

    public SplitShaftRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final SplitShaftBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        final Direction.Axis axis = ((IRotate) be.getBlockState().getBlock()).getRotationAxis(be.getBlockState());
        final float time = AnimationTickHolder.getRenderTime(be.getLevel());

        for (final Direction direction : Iterate.directionsInAxis(axis)) {
            float angle = time * be.getSpeed() * 3f / 10 % 360;
            angle *= be.getRotationSpeedModifier(direction);
            angle += getRotationOffsetForPosition(be, be.getBlockPos(), axis);

            final SuperByteBuffer shaft = CachedBuffers.partialFacing(AllPartialModels.ENCASED_SHAFT_HALF, be.getBlockState(), direction);
            kineticRotationTransform(shaft, be, axis, angle * Mth.DEG_TO_RAD, light).renderInto(ms.last(), buffer.getBuffer(SimSheets.solid()));
        }
    }
}
