package com.minecolonies.core.client.render;

import com.minecolonies.api.blocks.ModBlocks;
import com.minecolonies.core.client.render.worldevent.WorldEventContext;
import com.minecolonies.core.tileentities.TileEntityColonySign;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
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
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.minecolonies.api.util.constant.TranslationConstants.NEXT;
import static com.minecolonies.api.util.constant.TranslationConstants.PREVIOUS;
import static com.minecolonies.core.blocks.BlockColonySign.CONNECTED;

/**
 * Draws the turning colony signs with the text on them.
 */
public class TileEntityColonySignRenderer implements BlockEntityRenderer<TileEntityColonySign, TileEntityColonySignRenderer.State>
{
    private static final BlockDisplayContext DISPLAY_CONTEXT    = BlockDisplayContext.create();
    private static final int                 MAX_NAME_WIDTH     = 90;
    private static final int                 LINE_HEIGHT        = 8;
    private static final int                 DISTANCE_LINE      = 3;
    private static final float               HOVER_TEXT_SCALE   = 2.5f * 0.014f;

    private final BlockModelResolver blockModels;

    public TileEntityColonySignRenderer(final BlockEntityRendererProvider.Context context)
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
        @NotNull final TileEntityColonySign tileEntity,
        @NotNull final State state,
        final float partialTicks,
        @NotNull final Vec3 cameraPosition,
        @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tileEntity, state, partialTicks, cameraPosition, breakProgress);
        state.model.clear();
        state.lines.clear();

        final BlockState blockState = tileEntity.getBlockState();
        if (blockState.getBlock() != ModBlocks.blockColonySign)
        {
            return;
        }

        final boolean pointsElsewhere = tileEntity.getTargetColonyId() != tileEntity.getCachedSignAboveColony();
        state.rotation = tileEntity.getRelativeRotation();
        blockModels.update(state.model, ModBlocks.blockColonySign.defaultBlockState().setValue(CONNECTED, pointsElsewhere), DISPLAY_CONTEXT);

        final String colonyName = tileEntity.getColonyName();
        if (colonyName.isEmpty())
        {
            state.addLines("Unknown Colony", tileEntity.getColonyDistance(), 0);
        }
        else if (!tileEntity.getTargetColonyName().isEmpty() && pointsElsewhere)
        {
            state.addLines(colonyName, tileEntity.getColonyDistance(), -10);
            state.addLines(tileEntity.getTargetColonyName(), tileEntity.getTargetColonyDistance(), -60);
        }
        else
        {
            state.addLines(colonyName, tileEntity.getColonyDistance(), -35);
        }
    }

    @Override
    public void submit(@NotNull final State state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        if (state.model.isEmpty())
        {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.rotation));

        poseStack.pushPose();
        poseStack.translate(-0.5, -0.5, -0.5);
        state.model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();

        submitTextOnSide(state, poseStack, collector, 180);
        submitTextOnSide(state, poseStack, collector, 0);
        poseStack.popPose();
    }

    private static void submitTextOnSide(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final int rotation)
    {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.translate(0.0f, -0.1F, 0.2f);
        poseStack.scale(0.007F, -0.007F, 0.007F);
        for (final Line line : state.lines)
        {
            SignText.submit(poseStack, collector, state.lightCoords, line.text, line.y);
        }
        poseStack.popPose();
    }

    public static void renderSignHover(final WorldEventContext context)
    {
        final HitResult rayTraceResult = Minecraft.getInstance().hitResult;
        if (!(rayTraceResult instanceof final BlockHitResult blockRayTraceResult) || blockRayTraceResult.getType() == HitResult.Type.MISS)
        {
            return;
        }

        final BlockPos posAtCamera = blockRayTraceResult.getBlockPos();
        if (context.clientLevel.getBlockState(posAtCamera).getBlock() != ModBlocks.blockColonySign)
        {
            return;
        }

        if (context.clientLevel.getBlockEntity(posAtCamera) instanceof final TileEntityColonySign tileEntityColonySign)
        {
            if (!BlockPos.ZERO.equals(tileEntityColonySign.getPreviousPos()))
            {
                renderTextBoxAtPos(context, tileEntityColonySign.getPreviousPos(), Component.translatable(PREVIOUS));
            }
            if (!BlockPos.ZERO.equals(tileEntityColonySign.getNextPosition()))
            {
                renderTextBoxAtPos(context, tileEntityColonySign.getNextPosition(), Component.translatable(NEXT));
            }
        }
    }

    private static void renderTextBoxAtPos(final WorldEventContext context, final BlockPos pos, final Component text)
    {
        context.pushPoseCameraToPos(pos);
        context.renderLineBoxWithShadow(BlockPos.ZERO, 0xffffffff, WorldEventContext.DEFAULT_LINE_WIDTH * 2);

        final FormattedCharSequence line = Component.literal("[").append(text).append("]").getVisualOrderText();
        final int background = (int) (Minecraft.getInstance().options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
        context.poseStack.translate(0.5d, 0.6d, 0.5d);
        context.poseStack.mulPose(context.camera.orientation);
        context.poseStack.scale(HOVER_TEXT_SCALE, -HOVER_TEXT_SCALE, HOVER_TEXT_SCALE);
        context.collector.submitText(context.poseStack,
            -Minecraft.getInstance().font.width(line) / 2,
            0,
            line,
            false,
            Font.DisplayMode.SEE_THROUGH,
            LightCoordsUtil.FULL_BRIGHT,
            0xffffffff,
            background,
            0);
        context.popPose();
    }

    private record Line(String text, float y)
    {
    }

    public static class State extends BlockEntityRenderState
    {
        private final BlockModelRenderState model = new BlockModelRenderState();
        private final List<Line>            lines = new ArrayList<>();
        private float rotation;

        private void addLines(final String colonyName, final int distance, final int offset)
        {
            final Font font = Minecraft.getInstance().font;
            if (font.width(colonyName) > MAX_NAME_WIDTH)
            {
                final List<FormattedText> splitName = font.getSplitter().splitLines(colonyName, MAX_NAME_WIDTH, Style.EMPTY);
                for (int i = 0; i < Math.min(2, splitName.size()); i++)
                {
                    lines.add(new Line(splitName.get(i).getString(), i * LINE_HEIGHT + offset));
                }
            }
            else
            {
                lines.add(new Line(colonyName, offset));
            }
            lines.add(new Line(Component.translatable("com.minecolonies.coremod.dist.blocks", distance).getString(), DISTANCE_LINE * LINE_HEIGHT + offset));
        }
    }
}
