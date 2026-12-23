package com.minecolonies.core.client.render;

import net.minecraft.util.ARGB;
import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.entity.other.cavalry.CavalryHorseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/**
 * Overlay of cavalry horses showing how ready they are for combat.
 */
public class CavalryOverlayLayer extends RenderLayer<HorseRenderState, HorseModel>
{
    private static final int MAX_SEGMENTS = 5;
    private static final int COLOR        = ARGB.color(217, 255, 255, 255);

    public CavalryOverlayLayer(final RenderLayerParent<HorseRenderState, HorseModel> parent)
    {
        super(parent);
    }

    @Override
    public void submit(
        @NotNull final PoseStack poseStack,
        @NotNull final SubmitNodeCollector collector,
        final int light,
        @NotNull final HorseRenderState state,
        final float yRot,
        final float xRot)
    {
        if (!(state instanceof final State cavalry) || state.isInvisible)
        {
            return;
        }

        final Identifier texture = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/horse/cavalry_overlay_layer" + cavalry.segments + ".png");
        collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityTranslucent(texture), light, OverlayTexture.NO_OVERLAY, COLOR, null, state.outlineColor, null);
    }

    /**
     * Horse with its combat readiness.
     */
    public static class State extends HorseRenderState
    {
        /**
         * Readiness from 0 to 5
         */
        public int segments;

        public void extract(final CavalryHorseEntity horse)
        {
            final float threshold = horse.getMaxHealth() * CavalryHorseEntity.COMBAT_READINESS_THRESHOLD;
            final float cooldown = Math.max(0f, horse.getAnimalDataView() == null ? 0 : horse.getAnimalDataView().getCombatCooldown());
            final float readiness = Mth.clamp(1.0f - (cooldown / Math.max(0.001f, threshold)), 0f, 1f);
            segments = Mth.clamp((int) Math.floor(readiness * MAX_SEGMENTS + 0.0001f), 0, MAX_SEGMENTS);
        }
    }
}
