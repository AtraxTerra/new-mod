package com.minecolonies.core.client.render;

import com.minecolonies.core.blocks.BlockDecorationController;
import com.minecolonies.core.tileentities.TileEntityDecorationController;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Draws decoration controllers flush with the block they are attached to.
 */
public class TileEntityDecoControllerRenderer implements BlockEntityRenderer<BlockEntity, TileEntityDecoControllerRenderer.State>
{
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();

    private final BlockModelResolver blockModels;

    public TileEntityDecoControllerRenderer(final BlockEntityRendererProvider.Context context)
    {
        this.blockModels = context.blockModelResolver();
    }

    @NotNull
    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(
        @NotNull final BlockEntity tileEntity,
        @NotNull final State state,
        final float partialTicks,
        @NotNull final Vec3 cameraPosition,
        @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tileEntity, state, partialTicks, cameraPosition, breakProgress);
        state.model.clear();
        state.offset = Vec3.ZERO;

        final Level level = tileEntity.getLevel();
        if (level == null || !(tileEntity instanceof TileEntityDecorationController) || !(tileEntity.getBlockState().getBlock() instanceof BlockDecorationController))
        {
            return;
        }

        final BlockState controller = tileEntity.getBlockState();
        final Direction direction = controller.getValue(BlockDecorationController.FACING);
        final BlockPos attachedTo = tileEntity.getBlockPos().relative(direction);
        final VoxelShape shape = level.getBlockState(attachedTo).getShape(level, attachedTo);
        if (!shape.isEmpty() && !Block.isShapeFullBlock(shape))
        {
            state.offset = switch (direction)
            {
                case UP -> new Vec3(0, shape.min(Direction.Axis.Y), 0);
                case DOWN -> new Vec3(0, shape.max(Direction.Axis.Y) - 1, 0);
                case NORTH -> new Vec3(0, 0, shape.max(Direction.Axis.Z) - 1);
                case SOUTH -> new Vec3(0, 0, shape.min(Direction.Axis.Z));
                case EAST -> new Vec3(shape.min(Direction.Axis.X), 0, 0);
                case WEST -> new Vec3(shape.max(Direction.Axis.X) - 1, 0, 0);
            };
        }
        blockModels.update(state.model, controller, DISPLAY_CONTEXT);
    }

    @Override
    public void submit(@NotNull final State state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        if (state.model.isEmpty())
        {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(state.offset.x, state.offset.y, state.offset.z);
        state.model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState
    {
        private final BlockModelRenderState model = new BlockModelRenderState();
        private Vec3 offset = Vec3.ZERO;
    }
}
