package com.ldtteam.structurize.client;

import java.util.function.Function;
import java.util.EnumMap;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.ldtteam.common.compat.client.LevelTintGetter;
import net.minecraft.util.profiling.Profiler;
import com.ldtteam.structurize.Structurize;
import com.ldtteam.structurize.blockentities.BlockEntityTagSubstitution;
import com.ldtteam.structurize.blocks.ModBlocks;
import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.blueprints.v1.BlueprintUtils;
import com.ldtteam.structurize.client.fakelevel.BlueprintBlockAccess;
import com.ldtteam.structurize.component.CapturedBlock;
import com.ldtteam.structurize.storage.rendering.types.BlueprintPreviewData;
import com.ldtteam.structurize.tag.ModTags;
import com.ldtteam.structurize.util.BlockInfo;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.CrashReport;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.model.data.ModelData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * The renderer for blueprint.
 * Holds all information required to render a blueprint.
 */
public class BlueprintRenderer implements AutoCloseable
{
    private static final Logger LOGGER = LoggerFactory.getLogger(BlueprintRenderer.class);

    /**
     * Previews with greater alpha are rendered as solid
     */
    public static final float TRANSPARENCY_THRESHOLD = 0.99f;

    private static boolean hasWarnedExceptions = false;

    private final BlueprintBlockAccess blockAccess;
    List<Entity> entities = List.of();
    private List<BlockEntity> tileEntities;
    private Map<ChunkSectionLayer, RecordedGeometry> layers;
    private long lastGameTime;
    private boolean bypassMainFrustum = false;
    private Set<Object> crashingObjects = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Static factory utility method to handle the extraction of the values from the blueprint.
     *
     * @param blueprint The blueprint to create an instance for.
     * @return The renderer.
     */
    public static BlueprintRenderer buildRendererForBlueprint(final Blueprint blueprint)
    {
        final BlueprintBlockAccess blockAccess = new BlueprintBlockAccess(blueprint);
        return new BlueprintRenderer(blockAccess);
    }

    private BlueprintRenderer(final BlueprintBlockAccess blockAccess)
    {
        this.blockAccess = blockAccess;
    }

    /**
     * Updates blueprint reference if it has same hash.
     *
     * @param previewData blueprint and context from active structure
     */
    public void updateBlueprint(final BlueprintPreviewData previewData)
    {
        if (blockAccess.getLevelSource() != previewData.getBlueprint() && blockAccess.getLevelSource().hashCode() == previewData.getBlueprint().hashCode())
        {
            blockAccess.setLevelSource(previewData.getBlueprint());
        }
    }

    private void init(final BlueprintPreviewData previewData, final BlockPos anchorPos, final Map<Object, Exception> suppressedExceptions)
    {
        final Blueprint blueprint = previewData.getBlueprint();
        final Minecraft mc = Minecraft.getInstance();
        final ModelManager modelManager = mc.getModelManager();

        final Map<BlockPos, ModelData> teModelData = new HashMap<>();
        final Map<BlockPos, BlockEntity> tileEntitiesMap = BlueprintUtils.instantiateTileEntities(blueprint, blockAccess, teModelData);
        entities = BlueprintUtils.instantiateEntities(blueprint, blockAccess);

        blockAccess.setBlockEntities(tileEntitiesMap);
        blockAccess.setEntities(entities);
        blockAccess.setSolidSubstitutionOverride(previewData.getSolidSubstitutionOverride());
        blockAccess.setRenderBlocksNiceOverride(previewData.getRenderBlocksNice());

        // world position is part of the rendering cache only through colors, which are good enough from the first place
        final BlockAndTintGetter renderLevel = new LevelTintGetter(blockAccess, mc.level, anchorPos, teModelData);
        final ModelBlockRenderer blockRenderer = new ModelBlockRenderer(mc.options.ambientOcclusion().get(), true, mc.getBlockColors());
        final FluidRenderer fluidRenderer = new FluidRenderer(modelManager.getFluidStateModelSet());

        final Map<ChunkSectionLayer, RecordedGeometry> newLayers = new EnumMap<>(ChunkSectionLayer.class);
        final Function<ChunkSectionLayer, RecordedGeometry> layerGetter = layer -> newLayers.computeIfAbsent(layer, l -> new RecordedGeometry());
        final BlockQuadOutput quadOutput =
            (x, y, z, quad, instance) -> layerGetter.apply(quad.materialInfo().layer()).setOffset(0, 0, 0).putBlockBakedQuad(x, y, z, quad, instance);

        BlockModelLighter.enableCaching();
        for (final BlockInfo blockInfo : blueprint.getBlockInfoAsList())
        {
            final BlockPos blockPos = blockInfo.getPos();
            BlockState state = blockInfo.getState();
            // specially handle blockTagSub here cuz of block entity changes
            if (previewData.getRenderBlocksNice() && state.getBlock() == ModBlocks.blockTagSubstitution.get())
            {
                if (tileEntitiesMap.remove(blockPos) instanceof final BlockEntityTagSubstitution tagTE)
                {
                    final CapturedBlock replacement = tagTE.getReplacement();
                    state = replacement.blockState();

                    replacement.serializedBE().map(tag -> BlockEntity.loadStatic(blockPos, replacement.blockState(), tag, blueprint.getRegistryAccess())).ifPresent(newBe -> {
                        newBe.setLevel(blockAccess);
                        teModelData.put(blockPos, newBe.getModelData());
                        tileEntitiesMap.put(blockPos, newBe);
                    });
                }
                else
                {
                    state = Blocks.AIR.defaultBlockState();
                }
            }
            else
            {
                state = blockAccess.prepareBlockStateForRendering(state, blockPos);
            }

            final FluidState fluidState = state.getFluidState();
            final Map<ChunkSectionLayer, Integer> sizes = new EnumMap<>(ChunkSectionLayer.class);
            newLayers.forEach((layer, geometry) -> sizes.put(layer, geometry.size()));
            try
            {
                if (!fluidState.isEmpty())
                {
                    // fluids are tesselated relative to their chunk section
                    final int chunkOffsetX = blockPos.getX() - (blockPos.getX() & 15),
                        chunkOffsetY = blockPos.getY() - (blockPos.getY() & 15),
                        chunkOffsetZ = blockPos.getZ() - (blockPos.getZ() & 15);
                    final FluidRenderer.Output output = layer -> layerGetter.apply(layer).setOffset(chunkOffsetX, chunkOffsetY, chunkOffsetZ);

                    final var customRenderer = modelManager.getFluidStateModelSet().get(fluidState).customRenderer();
                    if (customRenderer == null || !customRenderer.renderFluid(fluidRenderer, fluidState, renderLevel, blockPos, output, state))
                    {
                        fluidRenderer.tesselate(renderLevel, blockPos, output, state, fluidState);
                    }
                }

                if (state.getRenderShape() == RenderShape.MODEL)
                {
                    blockRenderer.tesselateBlock(quadOutput,
                        blockPos.getX(),
                        blockPos.getY(),
                        blockPos.getZ(),
                        renderLevel,
                        blockPos,
                        state,
                        modelManager.getBlockStateModelSet().get(state),
                        state.getSeed(blockPos));
                }
            }
            catch (final Exception e)
            {
                newLayers.forEach((layer, geometry) -> geometry.truncate(sizes.getOrDefault(layer, 0)));
                suppressedExceptions.put(blockInfo, e);
            }
        }
        BlockModelLighter.clearCache();

        blockAccess.setSolidSubstitutionOverride(null);
        blockAccess.setRenderBlocksNiceOverride(Structurize.getConfig().getClient().renderPlaceholdersNice.get());

        newLayers.values().removeIf(RecordedGeometry::isEmpty);
        layers = newLayers;

        tileEntities = new ArrayList<>(tileEntitiesMap.values());
    }

    /**
     * Draws structure into world.
     */
    public void draw(final BlueprintPreviewData previewData, final BlockPos pos, final SubmitCustomGeometryEvent ctx)
    {
        // we've crashed hard before, full skip
        if (crashingObjects == null)
        {
            return;
        }

        try
        {
            final Map<Object, Exception> suppressedExceptions = drawUnsafe(previewData, pos, ctx);
            if (!suppressedExceptions.isEmpty())
            {
                if (!hasWarnedExceptions)
                {
                    hasWarnedExceptions = true;
                    Minecraft.getInstance().player.sendSystemMessage(Component.translatable("structurize.preview_renderer.exception"));
                }

                boolean crashReported = false;
                boolean isEmpty = true;
                for (final Map.Entry<Object, Exception> e : suppressedExceptions.entrySet())
                {
                    if (!crashingObjects.add(e.getKey()))
                    {
                        continue;
                    }
                    isEmpty = false;

                    if (e.getValue() instanceof final ReportedException reportedException)
                    {
                        printCrashReport(reportedException.getReport(), previewData);
                        crashReported = true;
                    }
                    else
                    {
                        LOGGER.error("", e.getValue());
                    }
                }

                if (!crashReported && !isEmpty)
                {
                    printCrashReport(CrashReport.forThrowable(new Exception(), "Small exception, rendering partially"), previewData);
                }
            }
        }
        catch (final Exception e)
        {
            printCrashReport(CrashReport.forThrowable(e, "Fatal exception, cannot render"), previewData);

            crashingObjects = null;
            Minecraft.getInstance().player.sendSystemMessage(
                Component.translatable("structurize.preview_renderer.cannot_render", previewData.getBlueprint().getName()));
        }
    }

    private static void printCrashReport(final CrashReport report, final BlueprintPreviewData previewData)
    {
        previewData.getBlueprint().describeSelfInCrashReport(report.addCategory("Blueprint"));
        LOGGER.error(report.getFriendlyReport(new ReportType("Problem during blueprint rendering", ReportType.TEST.nuggets())));
    }

    /**
     * Draws structure into world.
     * 
     * @return suppressed exceptions
     */
    public Map<Object, Exception> drawUnsafe(final BlueprintPreviewData previewData, final BlockPos pos, final SubmitCustomGeometryEvent ctx)
    {
        final BlockPos anchorPos = pos.subtract(previewData.getBlueprint().getPrimaryBlockOffset());

        final CameraRenderState camera = ctx.getLevelRenderState().cameraRenderState;

        // cull entire rendering
        if (!camera.cullFrustum.isVisible(previewData.getBlueprint().getAABB().move(anchorPos)) && !bypassMainFrustum)
        {
            return Map.of();
        }
     
        final Map<Object, Exception> suppressedExceptions = new IdentityHashMap<>();
        final Minecraft mc = Minecraft.getInstance();
        final long gameTime = mc.level.getGameTime();
        final PoseStack matrixStack = ctx.getPoseStack();
        final DeltaTracker deltaTracker = mc.getDeltaTracker();
        final SubmitNodeCollector collector = ctx.getSubmitNodeCollector();
        final ProfilerFiller profiler = Profiler.get();

        profiler.push("struct_render_init");
        
        // make sure instances are synced
        updateBlueprint(previewData);
        blockAccess.setWorldPos(anchorPos);

        // init
        if (layers == null)
        {
            init(previewData, anchorPos, suppressedExceptions);
        }

        profiler.popPush("struct_render_prepare");
        final Vec3 viewPosition = camera.pos;
        final Vec3 realRenderRootVecd = Vec3.atLowerCornerOf(anchorPos).subtract(viewPosition);

        final float partialTicks;
        {
            final Entity entity = mc.getCameraEntity() == null ? mc.player : mc.getCameraEntity();
            partialTicks = mc.level.tickRateManager().isEntityFrozen(entity) ? 1.0F : deltaTracker.getGameTimeDeltaPartialTick(!mc.level.tickRateManager().isFrozen());
        }

        final BlockEntityRenderDispatcher beDispatcher = mc.getBlockEntityRenderDispatcher();
        final EntityRenderDispatcher entityDispatcher = mc.getEntityRenderDispatcher();

        // everything inside of the blueprint thinks it is at blueprint local position
        final Vec3 localCameraPos = viewPosition.subtract(anchorPos.getX(), anchorPos.getY(), anchorPos.getZ());
        final CameraRenderState localCamera = createLocalCamera(camera, localCameraPos);
        entityDispatcher.prepare(mc.gameRenderer.mainCamera(), mc.crosshairPickEntity);
        beDispatcher.prepare(localCameraPos);

        final Frustum blueprintLocalFrustum = localCamera.cullFrustum;
        bypassMainFrustum = false;

        // Render blocks

        profiler.popPush("struct_render_blocks");
        submitBlockLayers(matrixStack, collector, realRenderRootVecd, previewData);

        profiler.popPush("struct_render_entities");
        // Entities

        matrixStack.pushPose();
        matrixStack.translate(realRenderRootVecd.x(), realRenderRootVecd.y(), realRenderRootVecd.z());
        for (final Entity entity : entities)
        {
            if (!entityDispatcher.shouldRender(entity, blueprintLocalFrustum, localCameraPos.x(), localCameraPos.y(), localCameraPos.z()))
            {
                continue;
            }

            if (gameTime != lastGameTime && entity.is(ModTags.PREVIEW_TICKING_ENTITIES))
            {
                try
                {
                    entity.tick();
                }
                catch (final Exception e)
                {
                    // well, noop
                    suppressedExceptions.put(entity, e);
                }
            }

            try
            {
                final EntityRenderState renderState = entityDispatcher.extractEntity(entity, partialTicks);
                entityDispatcher.submit(renderState, localCamera, renderState.x, renderState.y, renderState.z, matrixStack, collector);
            }
            catch (final Exception e)
            {
                // Oops
                suppressedExceptions.put(entity, e);
            }
        }
        matrixStack.popPose();

        // Block entities

        profiler.popPush("struct_render_blockentities");
        for (final BlockEntity tileEntity : tileEntities)
        {
            final BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = beDispatcher.getRenderer(tileEntity);
            if (renderer == null || !renderer.shouldRender(tileEntity, localCameraPos))
            {
                continue;
            }

            final BlockPos tePos = tileEntity.getBlockPos();
            final Vec3 realRenderTePos = realRenderRootVecd.add(tePos.getX(), tePos.getY(), tePos.getZ());

            if (gameTime != lastGameTime)
            {
                // hooks from EntityBlock#getTicker(Level, BlockState, BlockEntityType) for client side
                // either mc.level and anchorPos - particles, player distance etc.
                // or blockAccess and tePos - blueprint neighborhood
                if (tileEntity instanceof final SpawnerBlockEntity spawner)
                {
                    SpawnerBlockEntity.clientTick(mc.level, anchorPos.offset(tePos), blockAccess.getBlockState(tePos), spawner);
                }
                else if (tileEntity instanceof final EnchantingTableBlockEntity enchTable)
                {
                    EnchantingTableBlockEntity
                        .bookAnimationTick(mc.level, anchorPos.offset(tePos), blockAccess.getBlockState(tePos), enchTable);
                }
                else if (tileEntity instanceof final CampfireBlockEntity campfire)
                {
                    final BlockState bs = blockAccess.getBlockState(tePos);
                    if (bs.getBlock() instanceof CampfireBlock && bs.getValue(CampfireBlock.LIT))
                    {
                        CampfireBlockEntity.particleTick(mc.level, anchorPos.offset(tePos), bs, campfire);
                    }
                }
                else if (tileEntity instanceof final SkullBlockEntity skull)
                {
                    final BlockState bs = blockAccess.getBlockState(tePos);
                    if (bs.getBlock() instanceof SkullBlock && (bs.is(Blocks.DRAGON_HEAD) || bs.is(Blocks.DRAGON_WALL_HEAD) ||
                        bs.is(Blocks.PIGLIN_HEAD) ||
                        bs.is(Blocks.PIGLIN_WALL_HEAD)))
                    {
                        SkullBlockEntity.animation(blockAccess, tePos, bs, skull);
                    }
                }
                else if (tileEntity instanceof final BeaconBlockEntity beacon)
                {
                    // uses sound and applies buffs, but we dont want any of this since we're preview
                    BeaconBlockEntity.tick(blockAccess, tePos, blockAccess.getBlockState(tePos), beacon);
                }
                else if (tileEntity instanceof final VaultBlockEntity vault)
                {
                    VaultBlockEntity.Client.tick(mc.level, anchorPos.offset(tePos), blockAccess.getBlockState(tePos), vault.getClientData(), vault.getSharedData());
                }
                else if (tileEntity instanceof final TrialSpawnerBlockEntity trialSpawner)
                {
                    trialSpawner.getTrialSpawner().tickClient(mc.level, anchorPos.offset(tePos), blockAccess.getBlockState(tePos).getOptionalValue(TrialSpawnerBlock.OMINOUS).orElse(false));
                }
            }

            bypassMainFrustum |= renderer.shouldRenderOffScreen();
            if (!blueprintLocalFrustum.isVisible(renderer.getRenderBoundingBox(tileEntity)) && !renderer.shouldRenderOffScreen())
            {
                continue;
            }

            matrixStack.pushPose();
            matrixStack.translate(realRenderTePos.x(), realRenderTePos.y, realRenderTePos.z());

            try
            {
                final BlockEntityRenderState renderState =
                    beDispatcher.tryExtractRenderState(tileEntity, partialTicks, null, renderer.shouldRenderOffScreen());
                if (renderState != null)
                {
                    beDispatcher.submit(renderState, matrixStack, collector, localCamera);
                }
            }
            catch (Exception e)
            {
                suppressedExceptions.put(tileEntity, e);
            }

            matrixStack.popPose();
        }

        // restore vanilla setup
        beDispatcher.prepare(viewPosition);

        lastGameTime = gameTime;
        profiler.pop();

        return suppressedExceptions;
    }

    /**
     * @return copy of the camera moved to given position
     */
    private static CameraRenderState createLocalCamera(final CameraRenderState camera, final Vec3 pos)
    {
        final CameraRenderState localCamera = new CameraRenderState();
        localCamera.pos = pos;
        localCamera.blockPos = BlockPos.containing(pos);
        localCamera.xRot = camera.xRot;
        localCamera.yRot = camera.yRot;
        localCamera.initialized = camera.initialized;
        localCamera.smartCull = camera.smartCull;
        localCamera.orientation = camera.orientation;
        localCamera.fogType = camera.fogType;
        localCamera.fogData = camera.fogData;
        localCamera.hudFov = camera.hudFov;
        localCamera.depthFar = camera.depthFar;
        localCamera.projectionMatrix = camera.projectionMatrix;
        localCamera.viewRotationMatrix = camera.viewRotationMatrix;
        localCamera.entityRenderState = camera.entityRenderState;
        localCamera.cullFrustum = new Frustum(camera.cullFrustum);
        localCamera.cullFrustum.prepare(pos.x(), pos.y(), pos.z());
        return localCamera;
    }

    @Override
    public void close()
    {
        layers = null;
    }

    private void submitBlockLayers(final PoseStack matrixStack,
        final SubmitNodeCollector collector,
        final Vec3 renderRoot,
        final BlueprintPreviewData previewData)
    {
        final float alpha = getPreviewAlpha(previewData.getOverridePreviewTransparency());
        if (alpha <= 0)
        {
            return;
        }

        matrixStack.pushPose();
        // small shift prevents z-fighting with blocks in world
        matrixStack.translate(renderRoot.x() + 0.001, renderRoot.y() + 0.001, renderRoot.z() + 0.001);
        layers.forEach((layer, geometry) -> {
            final RenderType renderType = alpha < 1.0f ? RenderTypes.translucentMovingBlock() : switch (layer)
            {
                case SOLID -> RenderTypes.solidMovingBlock();
                case CUTOUT -> RenderTypes.cutoutMovingBlock();
                case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
            };
            collector.submitCustomGeometry(matrixStack, renderType, (pose, buffer) -> geometry.emit(pose, buffer, alpha));
        });
        matrixStack.popPose();
    }

    /**
     * @param overrideValue transparency requested by the preview, -1 to use the config
     * @return alpha to render blocks with, exactly 1 if they should not be transparent
     */
    private static float getPreviewAlpha(final float overrideValue)
    {
        final float alpha = overrideValue == -1
            ? Structurize.getConfig().getClient().rendererTransparency.get().floatValue()
            : Mth.clamp(overrideValue, 0, 1);

        return alpha < 0 || alpha > TRANSPARENCY_THRESHOLD ? 1.0f : alpha;
    }
}
