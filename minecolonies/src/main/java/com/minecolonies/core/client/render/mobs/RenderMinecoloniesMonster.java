package com.minecolonies.core.client.render.mobs;

import com.minecolonies.api.client.render.modeltype.RaiderRenderState;
import com.minecolonies.api.entity.mobs.AbstractEntityMinecoloniesMonster;
import com.minecolonies.core.client.render.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;

/**
 * Abstract for rendering a minecolonies monster.
 */
public abstract class RenderMinecoloniesMonster<T extends AbstractEntityMinecoloniesMonster, M extends HumanoidModel<RaiderRenderState>> extends HumanoidMobRenderer<T, RaiderRenderState, M>
{
    public RenderMinecoloniesMonster(final EntityRendererProvider.Context context, final M modelBipedIn, final float shadowSize)
    {
        this(context, modelBipedIn, shadowSize, true);
    }

    public RenderMinecoloniesMonster(final EntityRendererProvider.Context context, final M modelBipedIn, final float shadowSize, final boolean armor)
    {
        super(context, modelBipedIn, shadowSize);
        if (armor)
        {
            // No need to add armor to entities that don't wear any, saves us rendering performance.
            this.addLayer(new HumanoidArmorLayer<>(this,
                ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel<RaiderRenderState>::new),
                context.getEquipmentRenderer()));
        }
    }

    @NotNull
    @Override
    public RaiderRenderState createRenderState()
    {
        return new RaiderRenderState();
    }

    @Override
    public void extractRenderState(@NotNull final T raider, @NotNull final RaiderRenderState state, final float partialTicks)
    {
        super.extractRenderState(raider, state, partialTicks);
        state.textureId = raider.getTextureId();
        state.heightScale = (float) raider.getHeight();
    }

    @NotNull
    @Override
    protected HumanoidModel.ArmPose getArmPose(@NotNull final T raider, @NotNull final HumanoidArm arm)
    {
        return RenderUtils.getArmPose(raider, arm);
    }

    @Override
    public void submit(@NotNull final RaiderRenderState state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        poseStack.pushPose();
        poseStack.scale(1, state.heightScale, 1);
        super.submit(state, poseStack, collector, camera);
        poseStack.popPose();
    }
}
