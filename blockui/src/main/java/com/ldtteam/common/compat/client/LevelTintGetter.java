package com.ldtteam.common.compat.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.model.data.ModelData;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * Makes a (fake) level renderable, tints are taken from the real client level.
 *
 * @param level     where blocks come from
 * @param tintLevel where biome colors and shading come from
 * @param tintPos   position of the level origin in tintLevel
 * @param modelData model data by position in level
 */
public record LevelTintGetter(Level level, ClientLevel tintLevel, BlockPos tintPos, Map<BlockPos, ModelData> modelData) implements BlockAndTintGetter
{
    @Override
    public CardinalLighting cardinalLighting()
    {
        return tintLevel.cardinalLighting();
    }

    @Override
    public int getBlockTint(final BlockPos pos, final ColorResolver color)
    {
        return tintLevel.getBlockTint(pos.offset(tintPos), color);
    }

    @Override
    public LevelLightEngine getLightEngine()
    {
        return level.getLightEngine();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(final BlockPos pos)
    {
        return level.getBlockEntity(pos);
    }

    @Override
    public BlockState getBlockState(final BlockPos pos)
    {
        return level.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(final BlockPos pos)
    {
        return level.getFluidState(pos);
    }

    @Override
    public int getHeight()
    {
        return level.getHeight();
    }

    @Override
    public int getMinY()
    {
        return level.getMinY();
    }

    @Override
    public ModelData getModelData(final BlockPos pos)
    {
        return modelData.getOrDefault(pos, ModelData.EMPTY);
    }
}
