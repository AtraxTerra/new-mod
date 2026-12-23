package com.minecolonies.core.client.render.mobs.barbarians;

import com.minecolonies.core.event.ClientRegistryHandler;
import org.jetbrains.annotations.NotNull;
import com.minecolonies.api.client.render.modeltype.RaiderRenderState;
import com.minecolonies.api.entity.mobs.AbstractEntityMinecoloniesMonster;
import com.minecolonies.core.client.render.mobs.RenderMinecoloniesMonster;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.Identifier;

/**
 * Renderer used for Barbarians And Archer Barbarians.
 */
public class RendererBarbarian extends RenderMinecoloniesMonster<AbstractEntityMinecoloniesMonster, HumanoidModel<RaiderRenderState>>
{
    /**
     * Texture of the entity.
     */
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("minecolonies", "textures/entity/raiders/barbarian1.png");

    /**
     * Constructor method for renderer
     *
     * @param context the renderManager
     */
    public RendererBarbarian(final EntityRendererProvider.Context context)
    {
        super(context, new HumanoidModel<>(context.bakeLayer(ClientRegistryHandler.RAIDER)), 0.5F);
    }


    @Override
    public Identifier getTextureLocation(@NotNull final RaiderRenderState state)
    {
        return TEXTURE;
    }
}
