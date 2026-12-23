package com.minecolonies.core.client.render;

import com.minecolonies.core.client.render.worldevent.WorldRenderTypes;
import net.minecraft.util.ARGB;
import com.minecolonies.api.client.render.modeltype.CitizenModel;
import com.minecolonies.api.client.render.modeltype.CitizenRenderState;
import com.minecolonies.api.client.render.modeltype.IModelType;
import com.minecolonies.api.client.render.modeltype.ModModelTypes;
import com.minecolonies.api.client.render.modeltype.registry.IModelTypeRegistry;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.apiimp.initializer.ModModelTypeInitializer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.UUID;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Renderer for the citizens.
 */
public class RenderBipedCitizen extends MobRenderer<AbstractEntityCitizen, CitizenRenderState, CitizenModel>
{
    private static final float SHADOW_SIZE       = 0.5F;
    private static final int   GHOST_TINT        = ARGB.color(77, 255, 255, 255);
    private static final int   STATUS_ICON_RANGE = 64 * 64;

    public static boolean isItGhostTime = false;

    /**
     * Model to use when a model type is not known.
     */
    private final CitizenModel fallbackModel;

    public RenderBipedCitizen(final EntityRendererProvider.Context context)
    {
        super(context, new CitizenModel(context.bakeLayer(ModelLayers.PLAYER)), SHADOW_SIZE);
        this.fallbackModel = this.model;
        this.addLayer(new CitizenArmorLayer(this,
            ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel<CitizenRenderState>::new),
            ArmorModelSet.bake(ModelLayers.ZOMBIE_BABY_ARMOR, context.getModelSet(), HumanoidModel<CitizenRenderState>::new),
            context));
        this.addLayer(new ItemInHandLayer<>(this));
        ModModelTypeInitializer.init(context);
    }

    @NotNull
    @Override
    public CitizenRenderState createRenderState()
    {
        return new CitizenRenderState();
    }

    @Override
    public void extractRenderState(@NotNull final AbstractEntityCitizen citizen, @NotNull final CitizenRenderState state, final float partialTicks)
    {
        super.extractRenderState(citizen, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(citizen, state, partialTicks, this.itemModelResolver);
        state.rightArmPose = RenderUtils.getArmPose(citizen, HumanoidArm.RIGHT);
        state.leftArmPose = RenderUtils.getArmPose(citizen, HumanoidArm.LEFT);
        state.isPassenger = citizen.getVehicle() != null;

        final ICitizenDataView data = citizen.getCitizenDataView();
        final Identifier customTexture = data == null ? null : data.getCustomTexture();
        final UUID customHead = data == null ? null : data.getCustomTextureUUID();

        state.model = getModel(citizen, customTexture != null);
        state.texture = customTexture != null ? customTexture : citizen.getTexture();
        state.renderMetadata = citizen.getRenderMetadata();
        state.civilianId = citizen.getCivilianID();
        state.heightScale = data == null ? 1.0F : (float) data.getHeightModifier();
        state.ghost = isItGhostTime;
        state.statusIcon = data != null && data.hasVisibleStatus() && state.distanceToCameraSq <= STATUS_ICON_RANGE ? data.getStatusIcon() : null;
        state.displayHat = customHead == null && !citizen.hasPose(Pose.SLEEPING) && citizen.getItemBySlot(EquipmentSlot.HEAD).isEmpty();

        if (customHead == null)
        {
            state.customHead = null;
        }
        else if (state.customHead == null || !customHead.equals(state.customHead.partialProfile().id()))
        {
            state.customHead = ResolvableProfile.createUnresolved(customHead);
        }
    }

    @NotNull
    private CitizenModel getModel(final AbstractEntityCitizen citizen, final boolean customTexture)
    {
        if (customTexture)
        {
            return IModelTypeRegistry.getInstance().getModelType(ModModelTypes.CUSTOM_ID).getMaleModel();
        }

        final IModelType modelType = IModelTypeRegistry.getInstance().getModelType(citizen.getModelType());
        final CitizenModel model = modelType == null ? null : citizen.isFemale() ? modelType.getFemaleModel() : modelType.getMaleModel();
        return model == null ? fallbackModel : model;
    }

    @Override
    public void submit(@NotNull final CitizenRenderState state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        // Submitted models keep the reference, swapping the field per citizen is fine
        this.model = state.model == null ? fallbackModel : state.model;

        poseStack.pushPose();
        poseStack.scale(1, state.heightScale, 1);
        super.submit(state, poseStack, collector, camera);
        poseStack.popPose();
    }

    @Nullable
    @Override
    protected RenderType getRenderType(@NotNull final CitizenRenderState state, final boolean isBodyVisible, final boolean forceTransparent, final boolean appearGlowing)
    {
        return state.ghost && isBodyVisible ? RenderTypes.entityTranslucent(getTextureLocation(state)) : super.getRenderType(state, isBodyVisible, forceTransparent, appearGlowing);
    }

    @Override
    protected int getModelTint(@NotNull final CitizenRenderState state)
    {
        return state.ghost ? GHOST_TINT : super.getModelTint(state);
    }

    @Override
    protected void submitNameDisplay(@NotNull final CitizenRenderState state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        super.submitNameDisplay(state, poseStack, collector, camera);

        final Vec3 attachment = state.nameTagAttachment;
        if (state.nameTag == null || state.statusIcon == null || attachment == null)
        {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(attachment.x, attachment.y + 0.9, attachment.z);
        poseStack.mulPose(camera.orientation);
        poseStack.scale(0.025F, -0.025F, 0.025F);

        collector.submitCustomGeometry(poseStack, WorldRenderTypes.worldEntityIcon(state.statusIcon), (pose, buffer) -> {
            buffer.addVertex(pose, -5, 0, 0).setUv(0, 0).setColor(-1);
            buffer.addVertex(pose, -5, 10, 0).setUv(0, 1).setColor(-1);
            buffer.addVertex(pose, 5, 10, 0).setUv(1, 1).setColor(-1);
            buffer.addVertex(pose, 5, 0, 0).setUv(1, 0).setColor(-1);
        });

        poseStack.popPose();
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull final CitizenRenderState state)
    {
        return state.texture;
    }
}
