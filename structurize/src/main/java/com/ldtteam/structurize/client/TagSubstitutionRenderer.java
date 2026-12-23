package com.ldtteam.structurize.client;

import com.ldtteam.common.compat.client.BlockRendering;
import com.ldtteam.common.fakelevel.SingleBlockFakeLevel;
import com.ldtteam.structurize.blockentities.BlockEntityTagSubstitution;
import com.ldtteam.structurize.component.CapturedBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.model.data.ModelData;
import org.jspecify.annotations.Nullable;

/**
 * Tag anchor renderer; renders replacement block model inside of anchor "overlay" model.
 */
public class TagSubstitutionRenderer implements BlockEntityRenderer<BlockEntityTagSubstitution, TagSubstitutionRenderer.State>
{
    private static final CameraRenderState NO_CAMERA = new CameraRenderState();

    @Nullable
    private static SingleBlockFakeLevel renderLevel;

    public TagSubstitutionRenderer(final BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(final BlockEntityTagSubstitution blockEntity,
        final State state,
        final float partialTicks,
        final Vec3 cameraPosition,
        final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.replacement.extract(blockEntity.getReplacement(), partialTicks);
    }

    @Override
    public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera)
    {
        state.replacement.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0, camera);
    }

    public static class State extends BlockEntityRenderState
    {
        private final ReplacementState replacement = new ReplacementState();
    }

    /**
     * Captured block prepared for rendering, shared by block and item.
     */
    public static class ReplacementState
    {
        private BlockState blockState = Blocks.AIR.defaultBlockState();
        private ModelData modelData = ModelData.EMPTY;
        @Nullable
        private BlockEntityRenderState blockEntityState;

        public void extract(final CapturedBlock replacement, final float partialTicks)
        {
            blockState = replacement.blockState();
            modelData = ModelData.EMPTY;
            blockEntityState = null;

            final Minecraft mc = Minecraft.getInstance();
            final Level realLevel = mc.level;
            if (blockState.isAir() || realLevel == null || !replacement.hasBlockEntity())
            {
                return;
            }

            final BlockEntity blockEntity =
                BlockEntity.loadStatic(BlockPos.ZERO, blockState, replacement.serializedBE().get(), realLevel.registryAccess());
            if (blockEntity == null)
            {
                return;
            }

            if (renderLevel == null)
            {
                renderLevel = new SingleBlockFakeLevel(realLevel);
            }

            renderLevel.withFakeLevelContext(blockState, blockEntity, realLevel, fakeLevel -> {
                modelData = blockEntity.getModelData();

                final BlockEntityRenderDispatcher dispatcher = mc.getBlockEntityRenderDispatcher();
                final BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = dispatcher.getRenderer(blockEntity);
                if (renderer != null)
                {
                    blockEntityState = renderer.createRenderState();
                    renderer.extractRenderState(blockEntity, blockEntityState, partialTicks, Vec3.ZERO, null);
                }
            });
        }

        public void submit(final PoseStack poseStack,
            final SubmitNodeCollector collector,
            final int lightCoords,
            final int overlayCoords,
            final int outlineColor,
            final CameraRenderState camera)
        {
            if (blockState.isAir())
            {
                return;
            }

            poseStack.pushPose();
            poseStack.scale(0.995f, 0.995f, 0.995f);
            poseStack.translate(0.0025f, 0.0025f, 0.0025f);

            BlockRendering.submitBlock(blockState, modelData, poseStack, collector, lightCoords, overlayCoords, outlineColor, null);
            if (blockEntityState != null)
            {
                blockEntityState.lightCoords = lightCoords;
                Minecraft.getInstance().getBlockEntityRenderDispatcher().submit(blockEntityState, poseStack, collector, camera);
            }

            poseStack.popPose();
        }

        public void submit(final PoseStack poseStack,
            final SubmitNodeCollector collector,
            final int lightCoords,
            final int overlayCoords,
            final int outlineColor)
        {
            submit(poseStack, collector, lightCoords, overlayCoords, outlineColor, NO_CAMERA);
        }
    }
}
