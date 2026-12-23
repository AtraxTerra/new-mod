package com.minecolonies.api.client.render.modeltype;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * Everything raider models and renderers need to know about a raider, captured once per frame.
 */
public class RaiderRenderState extends HumanoidRenderState
{
    public int textureId;
    public float heightScale = 1.0F;
}
