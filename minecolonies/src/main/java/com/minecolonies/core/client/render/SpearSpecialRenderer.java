package com.minecolonies.core.client.render;

import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.client.model.SpearModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3fc;

/**
 * Draws the spear held in hand.
 */
public class SpearSpecialRenderer implements NoDataSpecialModelRenderer
{
    public static final  Identifier ID      = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "spear");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/spear.png");

    private final SpearModel model;

    public SpearSpecialRenderer(final SpearModel model)
    {
        this.model = model;
    }

    public static void submit(final SpearModel model, final PoseStack poseStack, final SubmitNodeCollector collector, final int light, final int overlay, final boolean foil, final int outlineColor)
    {
        collector.order(0).submitModel(model, Unit.INSTANCE, poseStack, TEXTURE, light, overlay, outlineColor, null);
        if (foil)
        {
            collector.order(1).submitModel(model, Unit.INSTANCE, poseStack, RenderTypes.entityGlint(), light, overlay, outlineColor, null);
        }
    }

    @Override
    public void submit(@NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, final int light, final int overlay, final boolean foil, final int outlineColor)
    {
        submit(model, poseStack, collector, light, overlay, foil, outlineColor);
    }

    @Override
    public void getExtents(@NotNull final Consumer<Vector3fc> output)
    {
        model.root().getExtentsForGui(new PoseStack(), output);
    }

    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked
    {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @NotNull
        @Override
        public MapCodec<Unbaked> type()
        {
            return MAP_CODEC;
        }

        @NotNull
        @Override
        public SpearSpecialRenderer bake(@NotNull final SpecialModelRenderer.BakingContext context)
        {
            return new SpearSpecialRenderer(new SpearModel(context.entityModelSet().bakeLayer(ModelLayers.TRIDENT)));
        }
    }
}
