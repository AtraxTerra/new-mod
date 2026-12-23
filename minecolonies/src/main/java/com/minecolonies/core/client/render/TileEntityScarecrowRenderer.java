package com.minecolonies.core.client.render;

import com.minecolonies.api.blocks.huts.AbstractBlockMinecoloniesDefault;
import com.minecolonies.api.tileentities.AbstractTileEntityScarecrow;
import com.minecolonies.api.tileentities.ScareCrowType;
import com.minecolonies.api.util.constant.Constants;
import com.minecolonies.core.blocks.BlockScarecrow;
import com.minecolonies.core.client.model.ScarecrowModel;
import com.minecolonies.core.event.ClientRegistryHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Class to render the scarecrow.
 */
public class TileEntityScarecrowRenderer implements BlockEntityRenderer<AbstractTileEntityScarecrow, TileEntityScarecrowRenderer.State>
{
    public static final  SpriteId            SCARECROW_A     = sprite("block/blockscarecrowpumpkin");
    public static final  SpriteId            SCARECROW_B     = sprite("block/blockscarecrownormal");
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();

    private final ScarecrowModel     model;
    private final SpriteGetter       sprites;
    private final BlockModelResolver blockModels;

    public TileEntityScarecrowRenderer(final BlockEntityRendererProvider.Context context)
    {
        this.model = new ScarecrowModel(context.bakeLayer(ClientRegistryHandler.SCARECROW));
        this.sprites = context.sprites();
        this.blockModels = context.blockModelResolver();
    }

    private static SpriteId sprite(final String path)
    {
        return new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.fromNamespaceAndPath(Constants.MOD_ID, path));
    }

    @NotNull
    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(
        @NotNull final AbstractTileEntityScarecrow tileEntity,
        @NotNull final State state,
        final float partialTicks,
        @NotNull final Vec3 cameraPosition,
        @Nullable final ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tileEntity, state, partialTicks, cameraPosition, breakProgress);
        final BlockState blockState = tileEntity.getBlockState();
        state.visible = blockState.getBlock() instanceof BlockScarecrow && blockState.getValue(BlockScarecrow.HALF) != DoubleBlockHalf.UPPER;
        state.lantern.clear();
        if (state.visible)
        {
            state.rotation = switch (blockState.getValue(AbstractBlockMinecoloniesDefault.FACING))
            {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            state.texture = tileEntity.getScarecrowType() == ScareCrowType.PUMPKINHEAD ? SCARECROW_A : SCARECROW_B;
            if (blockState.getValue(BlockScarecrow.LANTERN))
            {
                blockModels.update(state.lantern, Blocks.LANTERN.defaultBlockState(), DISPLAY_CONTEXT);
            }
        }
    }

    @Override
    public void submit(@NotNull final State state, @NotNull final PoseStack poseStack, @NotNull final SubmitNodeCollector collector, @NotNull final CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(state.rotation));
        collector.submitModel(model, Unit.INSTANCE, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.texture, sprites, 0, state.breakProgress);

        if (!state.lantern.isEmpty())
        {
            poseStack.mulPose(Axis.ZP.rotationDegrees(180f));
            poseStack.translate(0.6f, -0.6f, -0.375f);
            poseStack.scale(0.75f, 0.65f, 0.75f);
            state.lantern.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState
    {
        private final BlockModelRenderState lantern = new BlockModelRenderState();
        private boolean  visible;
        private int      rotation;
        private SpriteId texture = SCARECROW_B;
    }
}
