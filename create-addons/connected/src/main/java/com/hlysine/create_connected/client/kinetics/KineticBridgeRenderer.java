package com.hlysine.create_connected.client.kinetics;

import com.hlysine.create_connected.client.CCPartialModels;
import com.hlysine.create_connected.content.kineticbridge.KineticBridgeBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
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
 * Either half of a kinetic bridge: a shaft outside, and a coupler between the two halves.
 */
public class KineticBridgeRenderer<T extends KineticBlockEntity> implements BlockEntityRenderer<T, KineticBridgeRenderer.State> {

    private final boolean isDestination;

    private KineticBridgeRenderer(boolean isDestination) {
        this.isDestination = isDestination;
    }

    public static <T extends KineticBlockEntity> KineticBridgeRenderer<T> source(BlockEntityRendererProvider.Context context) {
        return new KineticBridgeRenderer<>(false);
    }

    public static <T extends KineticBlockEntity> KineticBridgeRenderer<T> destination(BlockEntityRendererProvider.Context context) {
        return new KineticBridgeRenderer<>(true);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T be, State state, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumbling) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumbling);
        CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
        Direction facing = state.blockState.getValue(KineticBridgeBlock.FACING);
        Direction outside = isDestination ? facing : facing.getOpposite();
        int color = KineticBlockEntityRenderer.getTintColor(be);

        state.shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state.blockState, outside)
                .cardinalLighting(cardinalLighting)
                .light(SmartBlockEntityRenderer.getLightCoords(level, state.blockPos.relative(outside)))
                .color(color).extractRenderState();
        state.coupler = CachedBuffers.partialFacing(isDestination ? CCPartialModels.KINETIC_BRIDGE_DESTINATION : CCPartialModels.KINETIC_BRIDGE_SOURCE, state.blockState, outside)
                .cardinalLighting(cardinalLighting)
                .light(SmartBlockEntityRenderer.getLightCoords(level, state.blockPos.relative(outside.getOpposite())))
                .color(color).extractRenderState();
        state.angle = KineticBlockEntityRenderer.getRotateAngleWithoutBeOffset(be, state, level);
    }

    @Override
    public void submit(State state, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        if (state.angle != null)
            ms.rotateAround(state.angle, 0.5f, 0.5f, 0.5f);
        state.shaft.submit(ms, queue);
        state.coupler.submit(ms, queue);
    }

    public static class State extends BlockEntityRenderState {
        SuperByteBufferRenderState shaft;
        SuperByteBufferRenderState coupler;
        @Nullable Quaternionf angle;
    }
}
