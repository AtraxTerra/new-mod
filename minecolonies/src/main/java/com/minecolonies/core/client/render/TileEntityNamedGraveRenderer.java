package com.minecolonies.core.client.render;

import com.minecolonies.api.blocks.ModBlocks;
import com.minecolonies.api.blocks.huts.AbstractBlockMinecoloniesDefault;
import com.minecolonies.core.tileentities.TileEntityNamedGrave;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Writes the name on graves.
 */
public class TileEntityNamedGraveRenderer implements BlockEntityRenderer<TileEntityNamedGrave, TileEntityNamedGraveRenderer.State>
{
    public TileEntityNamedGraveRenderer(final BlockEntityRendererProvider.Context context)
    {
    }

    @NotNull
    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(
        @NotNull final TileEntityNamedGrave tileEntity,
        @NotNull final State state,
        final float partialTicks,
        @NotNull final Vec3 cameraPosition,
        @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tileEntity, state, partialTicks, cameraPosition, breakProgress);
        final BlockState blockState = tileEntity.getBlockState();
        state.facing = blockState.getBlock() == ModBlocks.blockNamedGrave ? blockState.getValue(AbstractBlockMinecoloniesDefault.FACING) : null;
        state.lines = tileEntity.getTextLines().isEmpty() ? List.of("Unknown Citizen") : List.copyOf(tileEntity.getTextLines());
    }

    @Override
    public void submit(@NotNull final State state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        if (state.facing == null)
        {
            return;
        }

        poseStack.pushPose();

        // in front of the center point of the name plate
        switch (state.facing)
        {
            case NORTH -> poseStack.translate(0.5F, 1.18F, 0.48F);
            case SOUTH -> poseStack.translate(0.5F, 1.18F, 0.54F);
            case EAST -> poseStack.translate(0.54F, 1.18F, 0.5F);
            case WEST -> poseStack.translate(0.48F, 1.18F, 0.5F);
            default -> { }
        }
        poseStack.scale(0.006F, -0.006F, 0.006F); // size of the text font
        switch (state.facing)
        {
            case NORTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
            case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(270));
            default -> { }
        }

        for (int i = 0; i < state.lines.size(); i++)
        {
            SignText.submit(poseStack, collector, state.lightCoords, state.lines.get(i), i * 10f);
        }

        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState
    {
        @Nullable
        private Direction facing;
        private List<String> lines = List.of();
    }
}
