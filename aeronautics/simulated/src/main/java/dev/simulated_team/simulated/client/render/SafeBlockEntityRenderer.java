package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class SafeBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, SafeBlockEntityRenderer.State> {

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(final T be, final State state, final float partialTicks, final Vec3 camera, @Nullable final ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, crumbling);
        state.geometry.clear();

        if (be.hasLevel() && be.getBlockState().getBlock() != Blocks.AIR) {
            this.renderSafe(be, partialTicks, new PoseStack(), state.geometry, state.lightCoords, OverlayTexture.NO_OVERLAY);
        }
    }

    protected abstract void renderSafe(T be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay);

    @Override
    public void submit(final State state, final PoseStack ms, final SubmitNodeCollector collector, final CameraRenderState camera) {
        state.geometry.submit(ms, collector);
    }

    public static class State extends BlockEntityRenderState {
        public final RecordedGeometry geometry = new RecordedGeometry();
    }
}
