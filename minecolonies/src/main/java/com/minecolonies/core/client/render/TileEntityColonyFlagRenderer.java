package com.minecolonies.core.client.render;

import net.minecraft.world.phys.AABB;
import com.minecolonies.core.blocks.decorative.BlockColonyFlagBanner;
import com.minecolonies.core.blocks.decorative.BlockColonyFlagWallBanner;
import com.minecolonies.core.tileentities.TileEntityColonyFlag;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BannerRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Draws colony flags the way vanilla draws banners.
 */
public class TileEntityColonyFlagRenderer implements BlockEntityRenderer<TileEntityColonyFlag, TileEntityColonyFlagRenderer.State>
{
    private final BannerRenderer    bannerRenderer;
    private final ItemModelResolver itemModels;

    public TileEntityColonyFlagRenderer(final BlockEntityRendererProvider.Context context)
    {
        this.bannerRenderer = new BannerRenderer(context);
        this.itemModels = context.itemModelResolver();
    }

    @NotNull
    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(
        @NotNull final TileEntityColonyFlag tileEntity,
        @NotNull final State state,
        final float partialTicks,
        @NotNull final Vec3 cameraPosition,
        @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tileEntity, state, partialTicks, cameraPosition, breakProgress);
        state.baseColor = DyeColor.WHITE;
        state.patterns = tileEntity.getPatterns();

        final BlockState blockState = tileEntity.getBlockState();
        if (blockState.getBlock() instanceof BlockColonyFlagWallBanner)
        {
            final Direction facing = blockState.getValue(BlockColonyFlagWallBanner.HORIZONTAL_FACING);
            state.transformation = BannerRenderer.TRANSFORMATIONS.wallTransformation(facing);
            state.attachmentType = BannerBlock.AttachmentType.WALL;
            state.placeholderPos = Vec3.atCenterOf(BlockPos.ZERO).add(facing.getUnitVec3().scale(-0.4375D)).add(0, -0.479D, 0);
            state.placeholderRot = -facing.toYRot();
        }
        else
        {
            final int rotation = blockState.getBlock() instanceof BlockColonyFlagBanner ? blockState.getValue(BlockColonyFlagBanner.ROTATION) : 0;
            state.transformation = BannerRenderer.TRANSFORMATIONS.freeTransformations(rotation);
            state.attachmentType = BannerBlock.AttachmentType.GROUND;
            state.placeholderPos = new Vec3(0.5D, 1.0D, 0.5D);
            state.placeholderRot = -rotation * 360 / 16.0F;
        }

        final long time = tileEntity.getLevel() == null ? 0L : tileEntity.getLevel().getGameTime();
        final BlockPos pos = tileEntity.getBlockPos();
        state.phase = (Math.floorMod(pos.getX() * 7 + pos.getY() * 9 + pos.getZ() * 13 + time, 100L) + partialTicks) / 100.0F;

        // Shows builders where the flag is replaced
        state.placeholder.clear();
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getMainHandItem().getItem() instanceof BannerItem && mc.gameMode.getPlayerMode() == GameType.CREATIVE)
        {
            itemModels.updateForTopItem(state.placeholder, new ItemStack(com.ldtteam.structurize.blocks.ModBlocks.blockSubstitution.get()), ItemDisplayContext.FIXED, mc.level, null, 0);
        }
    }

    @Override
    public void submit(@NotNull final State state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        if (!state.placeholder.isEmpty())
        {
            poseStack.pushPose();
            poseStack.translate(state.placeholderPos.x, state.placeholderPos.y, state.placeholderPos.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(state.placeholderRot));
            poseStack.scale(0.75F, 0.75F, 0.75F);
            state.placeholder.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
        bannerRenderer.submit(state, poseStack, collector, camera);
    }

    @NotNull
    @Override
    public AABB getRenderBoundingBox(@NotNull final TileEntityColonyFlag tileEntity)
    {
        return new AABB(tileEntity.getBlockPos()).expandTowards(0, 1, 0).expandTowards(0, -1, 0);
    }

    public static class State extends BannerRenderState
    {
        private final ItemStackRenderState placeholder = new ItemStackRenderState();
        private Vec3  placeholderPos = Vec3.ZERO;
        private float placeholderRot;
    }
}
