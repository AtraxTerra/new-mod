package com.minecolonies.core.client.render;

import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.client.render.worldevent.ColonyBlueprintRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Item model property which is true while the build goggles do not show anything.
 */
public record GogglesDisabledProperty() implements ConditionalItemModelProperty
{
    public static final Identifier                        ID        = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "goggles_disabled");
    public static final MapCodec<GogglesDisabledProperty> MAP_CODEC = MapCodec.unit(new GogglesDisabledProperty());

    @Override
    public boolean get(@NotNull final ItemStack stack, @Nullable final ClientLevel level, @Nullable final LivingEntity owner, final int seed, @NotNull final ItemDisplayContext context)
    {
        return !ColonyBlueprintRenderer.willRenderBlueprints();
    }

    @NotNull
    @Override
    public MapCodec<GogglesDisabledProperty> type()
    {
        return MAP_CODEC;
    }
}
