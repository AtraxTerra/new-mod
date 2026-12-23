package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class KineticBlockEntityRenderer<T extends KineticBlockEntity> extends com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer<T, KineticBlockEntityRenderer.State> {

    private final ItemModelResolver items;

    public KineticBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
        this.items = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(final T be, final State state, final float partialTicks, final Vec3 camera, @Nullable final ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderState.extractBase(be, state, crumbling);
        state.block = be.getBlockState();
        state.filter = FilteringRenderer.getFilterRenderState(be, state.block, this.items, be.isVirtual() ? -1 : camera.distanceToSqr(Vec3.atCenterOf(state.blockPos)));
        state.geometry.clear();

        if (be.hasLevel() && be.getBlockState().getBlock() != Blocks.AIR) {
            this.renderSafe(be, partialTicks, new PoseStack(), state.geometry, state.lightCoords, OverlayTexture.NO_OVERLAY);
        }
    }

    protected void renderSafe(final T be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        final BlockState state = this.getRenderedBlockState(be);
        renderRotatingBuffer(be, this.getRotatedModel(be, state), ms, buffer.getBuffer(this.getRenderType(be, state)), light);
    }

    @Override
    public void submit(final State state, final PoseStack ms, final SubmitNodeCollector collector, final CameraRenderState camera) {
        if (state.filter != null) {
            state.filter.submit(state.block, collector, ms, state.lightCoords);
        }

        state.geometry.submit(ms, collector);
    }

    protected RenderType getRenderType(final T be, final BlockState state) {
        return SimSheets.solid();
    }

    protected SuperByteBuffer getRotatedModel(final T be, final BlockState state) {
        return CachedBuffers.block(KINETIC_BLOCK, state);
    }

    public static void renderRotatingKineticBlock(final KineticBlockEntity be, final BlockState renderedState, final PoseStack ms, final VertexConsumer buffer, final int light) {
        renderRotatingBuffer(be, CachedBuffers.block(KINETIC_BLOCK, renderedState), ms, buffer, light);
    }

    public static void renderRotatingBuffer(final KineticBlockEntity be, final SuperByteBuffer superBuffer, final PoseStack ms, final VertexConsumer buffer, final int light) {
        standardKineticRotationTransform(superBuffer, be, light).renderInto(ms.last(), buffer);
    }

    public static SuperByteBuffer standardKineticRotationTransform(final SuperByteBuffer buffer, final KineticBlockEntity be, final int light) {
        final Direction.Axis axis = getRotationAxisOf(be);
        return kineticRotationTransform(buffer, be, axis, getAngleForBe(be, be.getBlockPos(), axis), light);
    }

    public static SuperByteBuffer kineticRotationTransform(final SuperByteBuffer buffer, final KineticBlockEntity be, final Direction.Axis axis, final float angle, final int light) {
        buffer.light(light);
        buffer.rotateCentered(angle, Direction.get(Direction.AxisDirection.POSITIVE, axis));
        return buffer.color(getTintColor(be));
    }

    public static class State extends KineticRenderState {
        public final RecordedGeometry geometry = new RecordedGeometry();
        public BlockState block;
        public FilteringRenderer.@Nullable FilterRenderState filter;
    }
}
