package com.minecolonies.api.client.render.modeltype;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.Nullable;

/**
 * Everything citizen models and renderers need to know about a citizen, captured once per frame.
 */
public class CitizenRenderState extends HumanoidRenderState
{
    /**
     * Model to draw this citizen with, null when there is nothing to draw yet.
     */
    @Nullable
    public CitizenModel model;

    @Nullable
    public Identifier texture;

    /**
     * Metadata of the job, controls which tools are visible on the model.
     */
    public String renderMetadata = "";

    /**
     * Owner of the head to draw instead of the model's own one.
     */
    @Nullable
    public ResolvableProfile customHead;

    /**
     * Icon shown above the name.
     */
    @Nullable
    public Identifier statusIcon;

    public int civilianId;
    public boolean displayHat;
    public float heightScale = 1.0F;
    public boolean ghost;
}
