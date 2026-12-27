package com.hlysine.create_connected.client.redstone;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.content.redstone.analogLever.AnalogLeverRenderer;
import com.zurrtum.create.client.content.redstone.link.LinkRenderer;
import com.zurrtum.create.client.content.redstone.link.LinkRenderer.LinkRenderState;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import com.zurrtum.create.content.redstone.analogLever.AnalogLeverBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * An analog lever, and the items of its transmitter. Flywheel may draw the lever, but never the items.
 */
public class LinkedAnalogLeverRenderer extends AnalogLeverRenderer {
    private final ItemModelResolver itemModelResolver;

    public LinkedAnalogLeverRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public AnalogLeverRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AnalogLeverBlockEntity be, AnalogLeverRenderState renderState, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumbling) {
        super.extractRenderState(be, renderState, partialTicks, cameraPos, crumbling);
        State state = (State) renderState;
        state.isVisualized = VisualizationManager.supportsVisualization(be.getLevel());
        double distance = be.isVirtual() ? -1 : cameraPos.distanceToSqr(VecHelper.getCenterOf(state.blockPos));
        state.link = LinkRenderer.getLinkRenderState(be, itemModelResolver, distance);
    }

    @Override
    public void submit(AnalogLeverRenderState renderState, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        State state = (State) renderState;
        if (state.link != null)
            state.link.render(state.blockState, queue, ms, state.lightCoords);
        if (!state.isVisualized)
            super.submit(state, ms, queue, camera);
    }

    public static class State extends AnalogLeverRenderState {
        @Nullable LinkRenderState link;
        boolean isVisualized;
    }
}
