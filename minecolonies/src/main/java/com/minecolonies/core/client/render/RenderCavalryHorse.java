package com.minecolonies.core.client.render;

import com.minecolonies.core.entity.other.cavalry.CavalryHorseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HorseRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla horse with the readiness overlay on top. The vanilla renderer is final, so this wraps one.
 */
public class RenderCavalryHorse extends EntityRenderer<CavalryHorseEntity, CavalryOverlayLayer.State>
{
    private final HorseRenderer horseRenderer;

    public RenderCavalryHorse(final EntityRendererProvider.Context context)
    {
        super(context);
        this.horseRenderer = new HorseRenderer(context);
        this.horseRenderer.addLayer(new CavalryOverlayLayer(this.horseRenderer));
        this.shadowRadius = 0.75F;
    }

    @NotNull
    @Override
    public CavalryOverlayLayer.State createRenderState()
    {
        return new CavalryOverlayLayer.State();
    }

    @Override
    public void extractRenderState(@NotNull final CavalryHorseEntity horse, @NotNull final CavalryOverlayLayer.State state, final float partialTicks)
    {
        horseRenderer.extractRenderState(horse, state, partialTicks);
        state.extract(horse);
    }

    @Override
    public void submit(@NotNull final CavalryOverlayLayer.State state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        horseRenderer.submit(state, poseStack, collector, camera);
    }
}
