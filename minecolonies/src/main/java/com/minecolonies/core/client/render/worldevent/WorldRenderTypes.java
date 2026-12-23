package com.minecolonies.core.client.render.worldevent;

import com.minecolonies.api.util.constant.Constants;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/**
 * Render types which vanilla does not have.
 */
public final class WorldRenderTypes
{
    private static final RenderPipeline ENTITY_ICON_PIPELINE = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pipeline/entity_icon"))
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
        .withCull(false)
        .build();

    private static final Function<Identifier, RenderType> WORLD_ENTITY_ICON = Util.memoize(
        texture -> RenderType.create("minecolonies_entity_icon", RenderSetup.builder(ENTITY_ICON_PIPELINE).withTexture("Sampler0", texture).createRenderSetup()));

    private WorldRenderTypes()
    {
    }

    /**
     * Icon which is visible through walls, vertices need position, uv and color.
     */
    public static RenderType worldEntityIcon(final Identifier texture)
    {
        return WORLD_ENTITY_ICON.apply(texture);
    }

    public static void registerPipelines(final RegisterRenderPipelinesEvent event)
    {
        event.registerPipeline(ENTITY_ICON_PIPELINE);
    }
}
