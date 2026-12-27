package com.hlysine.create_connected.client.kinetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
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
 * A cogwheel on a shaft, inside of a chain drive.
 */
public class ChainCogwheelRenderer implements BlockEntityRenderer<KineticBlockEntity, ChainCogwheelRenderer.State> {

    public ChainCogwheelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(KineticBlockEntity be, State state, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumbling) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumbling);
        Direction.Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(state.blockState);
        Direction direction = axis.getPositive();
        state.cogwheel = part(AllPartialModels.SHAFTLESS_COGWHEEL, be, state, direction, level);
        state.shaft = part(AllPartialModels.SHAFT, be, state, direction, level);
        state.angle = KineticBlockEntityRenderer.getRotateAngleWithoutBeOffset(axis, direction, be, state, level);
    }

    private static SuperByteBufferRenderState part(PartialModel model, KineticBlockEntity be, State state, Direction direction, @Nullable Level level) {
        CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
        return CachedBuffers.partialFacingVertical(model, state.blockState, direction)
                .cardinalLighting(cardinalLighting)
                .light(state.lightCoords)
                .color(KineticBlockEntityRenderer.getTintColor(be))
                .extractRenderState();
    }

    @Override
    public void submit(State state, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        if (state.angle != null)
            ms.rotateAround(state.angle, 0.5f, 0.5f, 0.5f);
        state.cogwheel.submit(ms, queue);
        state.shaft.submit(ms, queue);
    }

    public static class State extends BlockEntityRenderState {
        SuperByteBufferRenderState cogwheel;
        SuperByteBufferRenderState shaft;
        @Nullable Quaternionf angle;
    }
}
