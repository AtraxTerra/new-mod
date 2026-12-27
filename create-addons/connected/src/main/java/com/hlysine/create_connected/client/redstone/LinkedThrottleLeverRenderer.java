package com.hlysine.create_connected.client.redstone;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.content.redstone.link.LinkRenderer;
import com.zurrtum.create.client.content.redstone.link.LinkRenderer.LinkRenderState;
import dev.simulated_team.simulated.client.render.SafeBlockEntityRenderer;
import dev.simulated_team.simulated.content.blocks.throttle_lever.ThrottleLeverBlockEntity;
import dev.simulated_team.simulated.content.blocks.throttle_lever.ThrottleLeverRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Only loaded when Create Simulated is there.
 */
public class LinkedThrottleLeverRenderer extends ThrottleLeverRenderer {
    private final ItemModelResolver itemModelResolver;

    public LinkedThrottleLeverRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public SafeBlockEntityRenderer.State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ThrottleLeverBlockEntity be, SafeBlockEntityRenderer.State renderState, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumbling) {
        super.extractRenderState(be, renderState, partialTicks, cameraPos, crumbling);
        double distance = be.isVirtual() ? -1 : cameraPos.distanceToSqr(VecHelper.getCenterOf(renderState.blockPos));
        ((State) renderState).link = LinkRenderer.getLinkRenderState(be, itemModelResolver, distance);
    }

    @Override
    public void submit(SafeBlockEntityRenderer.State renderState, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        super.submit(renderState, ms, queue, camera);
        LinkRenderState link = ((State) renderState).link;
        if (link != null)
            link.render(renderState.blockState, queue, ms, renderState.lightCoords);
    }

    public static class State extends SafeBlockEntityRenderer.State {
        @Nullable LinkRenderState link;
    }
}
