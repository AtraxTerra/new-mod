package com.hlysine.create_connected.client.kinetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityVisual;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

/**
 * Draws the shafts without Flywheel, see {@link ShaftHalvesVisual}.
 */
public class ShaftHalvesRenderer<T extends KineticBlockEntity> implements BlockEntityRenderer<T, ShaftHalvesRenderer.State> {

    public ShaftHalvesRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T be, State state, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumbling) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumbling);
        CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
        int color = KineticBlockEntityRenderer.getTintColor(be);

        for (Direction face : Iterate.directions) {
            int i = face.get3DDataValue();
            state.shafts[i] = null;
            state.angles[i] = null;
            if (!ShaftHalves.has(be, state.blockState, face))
                continue;
            Direction.Axis axis = face.getAxis();
            state.shafts[i] = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state.blockState, face)
                    .cardinalLighting(cardinalLighting).light(state.lightCoords).color(color).extractRenderState();
            state.angles[i] = KineticBlockEntityRenderer.getRotateAngle(
                    KineticBlockEntityRenderer.getProgress(ShaftHalves.speed(be, face), level),
                    KineticBlockEntityVisual.rotationOffset(state.blockState, axis, state.blockPos),
                    axis);
        }
    }

    @Override
    public void submit(State state, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        for (int i = 0; i < state.shafts.length; i++) {
            if (state.shafts[i] == null)
                continue;
            ms.pushPose();
            if (state.angles[i] != null)
                ms.rotateAround(state.angles[i], 0.5f, 0.5f, 0.5f);
            state.shafts[i].submit(ms, queue);
            ms.popPose();
        }
    }

    public static class State extends BlockEntityRenderState {
        final @Nullable SuperByteBufferRenderState[] shafts = new SuperByteBufferRenderState[6];
        final @Nullable Quaternionf[] angles = new Quaternionf[6];
    }
}
