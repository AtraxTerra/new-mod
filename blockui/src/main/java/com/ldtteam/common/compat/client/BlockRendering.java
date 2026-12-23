package com.ldtteam.common.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Rendering of single blocks outside of chunks.
 */
public final class BlockRendering
{
    private BlockRendering()
    {
    }

    /**
     * Submits the block model, block entity renderers are not involved.
     *
     * @param renderType type to use, null to select it by the model
     */
    public static void submitBlock(final BlockState state,
        final ModelData modelData,
        final PoseStack poseStack,
        final SubmitNodeCollector collector,
        final int lightCoords,
        final int overlayCoords,
        final int outlineColor,
        @Nullable final RenderType renderType)
    {
        if (state.getRenderShape() != RenderShape.MODEL)
        {
            return;
        }

        final Minecraft mc = Minecraft.getInstance();
        final MovingBlockRenderState level = new MovingBlockRenderState();
        level.blockState = state;
        level.modelData = modelData;

        final BlockStateModel model = mc.getModelManager().getBlockStateModelSet().get(state);
        final List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(level, BlockPos.ZERO, state, RandomSource.create(state.getSeed(BlockPos.ZERO)), parts);
        if (parts.isEmpty())
        {
            return;
        }

        final List<BlockTintSource> tintSources = mc.getBlockColors().getTintSources(state);
        final int[] tints = new int[tintSources.size()];
        for (int i = 0; i < tints.length; i++)
        {
            final BlockTintSource source = tintSources.get(i);
            tints[i] = source == null ? -1 : source.color(state);
        }

        collector.submitBlockModel(poseStack,
            renderType == null ? Sheets.cutoutBlockItemSheet() : renderType,
            parts,
            tints,
            lightCoords,
            overlayCoords,
            outlineColor);
    }
}
