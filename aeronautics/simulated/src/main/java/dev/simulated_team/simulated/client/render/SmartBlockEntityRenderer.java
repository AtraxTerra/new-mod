package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The renderer of Create draws the filter and link slots
 */
public class SmartBlockEntityRenderer<T extends SmartBlockEntity> extends com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer<T, SmartBlockEntityRenderer.State> {

    public SmartBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(final T be, final State state, final float partialTicks, final Vec3 camera, @Nullable final ModelFeatureRenderer.CrumblingOverlay crumbling) {
        super.extractRenderState(be, state, partialTicks, camera, crumbling);
        state.geometry.clear();

        if (be.hasLevel() && be.getBlockState().getBlock() != Blocks.AIR) {
            this.renderSafe(be, partialTicks, new PoseStack(), state.geometry, state.lightCoords, OverlayTexture.NO_OVERLAY);
        }
    }

    protected void renderSafe(final T be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
    }

    @Override
    public void submit(final State state, final PoseStack ms, final SubmitNodeCollector collector, final CameraRenderState camera) {
        super.submit(state, ms, collector, camera);
        state.geometry.submit(ms, collector);
    }

    public static class State extends SmartRenderState {
        public final RecordedGeometry geometry = new RecordedGeometry();
    }
}
