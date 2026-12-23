package com.minecolonies.core.client.render;

import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.entity.other.NewBobberEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

/**
 * Determines how the fish hook is rendered.
 */
public class RenderFishHook extends EntityRenderer<NewBobberEntity, FishingHookRenderState>
{
    private static final Identifier TEXTURE     = Identifier.withDefaultNamespace("textures/entity/fishing/fishing_hook.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TEXTURE);
    private static final int        LINE_STEPS  = 16;

    public RenderFishHook(final EntityRendererProvider.Context context)
    {
        super(context);
    }

    @NotNull
    @Override
    public FishingHookRenderState createRenderState()
    {
        return new FishingHookRenderState();
    }

    @Override
    public boolean shouldRender(@NotNull final NewBobberEntity entity, @NotNull final Frustum frustum, final double x, final double y, final double z)
    {
        return entity.getOwner() instanceof AbstractEntityCitizen && super.shouldRender(entity, frustum, x, y, z);
    }

    @Override
    protected boolean affectedByCulling(@NotNull final NewBobberEntity entity)
    {
        return false;
    }

    @Override
    public void extractRenderState(@NotNull final NewBobberEntity entity, @NotNull final FishingHookRenderState state, final float partialTicks)
    {
        super.extractRenderState(entity, state, partialTicks);
        state.lineOriginOffset = Vec3.ZERO;
        if (entity.getOwner() instanceof final AbstractEntityCitizen citizen)
        {
            final int hand = (citizen.getMainArm() == HumanoidArm.RIGHT) == citizen.getMainHandItem().is(Items.FISHING_ROD) ? 1 : -1;
            final float yRot = Mth.lerp(partialTicks, citizen.yBodyRotO, citizen.yBodyRot) * Mth.DEG_TO_RAD;
            final double sin = Mth.sin(yRot);
            final double cos = Mth.cos(yRot);
            final double side = hand * 0.35D;

            state.lineOriginOffset = citizen.getPosition(partialTicks)
                .add(-cos * side - sin * 0.8D, citizen.getEyeHeight() - 0.45D + (citizen.isCrouching() ? -0.1875D : 0.0D), -sin * side + cos * 0.8D)
                .subtract(entity.getPosition(partialTicks).add(0.0D, 0.25D, 0.0D));
        }
    }

    @Override
    public void submit(@NotNull final FishingHookRenderState state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(camera.orientation);
        final int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
            vertex(buffer, pose, light, 0.0F, 0, 0, 1);
            vertex(buffer, pose, light, 1.0F, 0, 1, 1);
            vertex(buffer, pose, light, 1.0F, 1, 1, 0);
            vertex(buffer, pose, light, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();

        final Vec3 line = state.lineOriginOffset;
        final float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
            for (int i = 0; i < LINE_STEPS; i++)
            {
                final float from = (float) i / LINE_STEPS;
                final float to = (float) (i + 1) / LINE_STEPS;
                stringVertex(line, buffer, pose, from, to, width);
                stringVertex(line, buffer, pose, to, from, width);
            }
        });
        super.submit(state, poseStack, collector, camera);
    }

    private static void vertex(final VertexConsumer buffer, final PoseStack.Pose pose, final int light, final float x, final int y, final int u, final int v)
    {
        buffer.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void stringVertex(final Vec3 line, final VertexConsumer buffer, final PoseStack.Pose pose, final float at, final float next, final float width)
    {
        final float x = (float) line.x * at;
        final float y = (float) line.y * (at * at + at) * 0.5F + 0.25F;
        final float z = (float) line.z * at;
        final Vector3f normal = new Vector3f((float) line.x * next - x, (float) line.y * (next * next + next) * 0.5F + 0.25F - y, (float) line.z * next - z).normalize();
        buffer.addVertex(pose, x, y, z).setColor(0xff000000).setNormal(pose, normal.x, normal.y, normal.z).setLineWidth(width);
    }
}
