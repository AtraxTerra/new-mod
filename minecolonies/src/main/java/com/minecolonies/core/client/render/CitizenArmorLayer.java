package com.minecolonies.core.client.render;

import com.minecolonies.api.client.render.modeltype.CitizenModel;
import com.minecolonies.api.client.render.modeltype.CitizenRenderState;
import com.minecolonies.api.util.Log;
import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.event.ClientEventHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Armor of the citizens, also draws the player head of citizens which have one.
 */
public class CitizenArmorLayer extends HumanoidArmorLayer<CitizenRenderState, CitizenModel, HumanoidModel<CitizenRenderState>>
{
    /**
     * Armor of other mods which crashed when rendered on a citizen.
     */
    private static final Set<Item> DISABLED_FROM_RENDERING = new HashSet<>();

    private final SkullModelBase        headModel;
    private final PlayerSkinRenderCache skins;

    public CitizenArmorLayer(
        final RenderLayerParent<CitizenRenderState, CitizenModel> parentLayer,
        final ArmorModelSet<HumanoidModel<CitizenRenderState>> models,
        final ArmorModelSet<HumanoidModel<CitizenRenderState>> babyModels,
        final EntityRendererProvider.Context context)
    {
        super(parentLayer, models, babyModels, context.getEquipmentRenderer());
        this.headModel = new SkullModel(context.bakeLayer(ModelLayers.PLAYER_HEAD));
        this.skins = context.getPlayerSkinRenderCache();
    }

    @Override
    public void submit(
        @NotNull final PoseStack poseStack,
        @NotNull final SubmitNodeCollector collector,
        final int light,
        @NotNull final CitizenRenderState state,
        final float yRot,
        final float xRot)
    {
        if (state.isInvisible)
        {
            return;
        }

        if (state.customHead != null)
        {
            final SkullModelBase.State headState = new SkullModelBase.State();
            headState.yRot = yRot;
            headState.xRot = xRot;
            collector.submitModel(headModel, headState, poseStack, skins.getOrDefault(state.customHead).renderType(), light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        }

        state.headEquipment = withoutDisabled(state.headEquipment);
        state.chestEquipment = withoutDisabled(state.chestEquipment);
        state.legsEquipment = withoutDisabled(state.legsEquipment);
        state.feetEquipment = withoutDisabled(state.feetEquipment);

        try
        {
            super.submit(poseStack, collector, light, state, yRot, xRot);
        }
        catch (final Exception e)
        {
            for (final ItemStack stack : List.of(state.headEquipment, state.chestEquipment, state.legsEquipment, state.feetEquipment))
            {
                // Vanilla and our own armor is not to blame
                final String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
                if (stack.isEmpty() || namespace.equals(Identifier.DEFAULT_NAMESPACE) || namespace.equals(Constants.MOD_ID))
                {
                    continue;
                }

                Log.getLogger().warn("Error rendering armor: " + stack + " report to the armor's mod.", e);
                DISABLED_FROM_RENDERING.add(stack.getItem());
                ClientEventHandler.extraItemTooltips.put(stack.getItem(),
                    Component.literal("This armor is causing errors when rendering on citizens, check your latest.log and report to the respective armor mod.").withStyle(ChatFormatting.RED));
            }
        }
    }

    private static ItemStack withoutDisabled(final ItemStack stack)
    {
        return DISABLED_FROM_RENDERING.contains(stack.getItem()) ? ItemStack.EMPTY : stack;
    }
}
