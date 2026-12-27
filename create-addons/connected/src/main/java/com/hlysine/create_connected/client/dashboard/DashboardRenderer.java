package com.hlysine.create_connected.client.dashboard;

import com.hlysine.create_connected.content.dashboard.DashboardBlock;
import com.hlysine.create_connected.content.dashboard.DashboardBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Writes on the dashboard as vanilla does on signs.
 */
public class DashboardRenderer implements BlockEntityRenderer<DashboardBlockEntity, DashboardRenderer.State> {

    private static final int OUTLINE_RENDER_DISTANCE = Mth.square(16);
    private static final float TEXT_SCALE = 0.015625f * 0.52f;

    private final Font font;

    public DashboardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.font();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DashboardBlockEntity be, State state, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumbling);
        SignText text = be.getText();
        state.lineHeight = be.getTextLineHeight();
        state.lines = text.getRenderMessages(Minecraft.getInstance().isTextFilteringEnabled(), line -> {
            List<FormattedCharSequence> split = font.split(line, be.getMaxTextLineWidth());
            return split.isEmpty() ? FormattedCharSequence.EMPTY : split.getFirst();
        });
        int darkColor = AbstractSignRenderer.getDarkColor(text);
        if (text.hasGlowingText()) {
            state.textLight = LightCoordsUtil.FULL_BRIGHT;
            state.textColor = text.getColor().getTextColor();
            state.outlineColor = isOutlineVisible(be, state.textColor) ? darkColor : 0;
        } else {
            state.textLight = state.lightCoords;
            state.textColor = darkColor;
            state.outlineColor = 0;
        }
    }

    @Override
    public void submit(State state, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-state.blockState.getValue(DashboardBlock.FACING).toYRot()));
        ms.translate(-0.5, -0.5, -0.5);

        ms.translate(0.5, 12 / 16f, 9 / 16f);
        ms.mulPose(Axis.XP.rotationDegrees(-66.80141f));
        ms.translate(0, 3.5 / 16f, 0.15 / 16f);
        ms.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);

        int midpoint = SignText.LINES * state.lineHeight / 2;
        for (int i = 0; i < SignText.LINES; i++) {
            FormattedCharSequence line = state.lines[i];
            queue.submitText(ms, -font.width(line) / 2f, i * state.lineHeight - midpoint, line, false,
                    Font.DisplayMode.POLYGON_OFFSET, state.textLight, state.textColor, 0, state.outlineColor);
        }
        ms.popPose();
    }

    private static boolean isOutlineVisible(DashboardBlockEntity be, int color) {
        if (color == DyeColor.BLACK.getTextColor())
            return true;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player != null && minecraft.options.getCameraType().isFirstPerson() && player.isScoping())
            return true;
        Entity camera = minecraft.getCameraEntity();
        return camera != null && camera.distanceToSqr(Vec3.atCenterOf(be.getBlockPos())) < OUTLINE_RENDER_DISTANCE;
    }

    public static class State extends BlockEntityRenderState {
        FormattedCharSequence[] lines;
        int lineHeight;
        int textLight;
        int textColor;
        int outlineColor;
    }
}
