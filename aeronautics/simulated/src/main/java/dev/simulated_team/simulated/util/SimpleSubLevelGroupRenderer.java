package dev.simulated_team.simulated.util;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.render.EntityRenderTransform;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderState;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderTransforms;
import dev.ryanhcode.sable.sublevel.render.SubLevelSection;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * Draws sub-levels without the world around them into a texture
 */
public class SimpleSubLevelGroupRenderer {
    private static boolean rendering = false;
    private static @Nullable GpuTextureView lightmapOverride;

    private static @Nullable ProjectionMatrixBuffer projectionBuffer;
    private static @Nullable DynamicTexture terrainLightmap;
    private static @Nullable DynamicTexture blockEntityLightmap;
    private static final SubmitNodeStorage SUBMITS = new SubmitNodeStorage();

    /**
     * If a group is being drawn, instead of the level
     */
    public static boolean isRendering() {
        return rendering;
    }

    /**
     * What replaces the lightmap of the level, or null
     */
    public static @Nullable GpuTextureView getLightmapOverride() {
        return lightmapOverride;
    }

    /**
     * @return the chain of sub-levels that should render with a given sub-level into a diagram
     */
    public static Collection<ClientSubLevel> getRenderedChain(final ClientSubLevel subLevel) {
        final ObjectOpenHashSet<ClientSubLevel> visited = new ObjectOpenHashSet<>();
        final ObjectOpenHashSet<ClientSubLevel> frontier = new ObjectOpenHashSet<>();

        frontier.add(subLevel);

        while (!frontier.isEmpty()) {
            final ClientSubLevel current = frontier.iterator().next();

            frontier.remove(current);
            visited.add(current);

            final Iterable<SubLevel> intersecting = Sable.HELPER.getAllIntersecting(current.getLevel(), new BoundingBox3d(current.boundingBox()));

            // Intersecting dependencies
            for (final SubLevel neighbor : intersecting) {
                final ClientSubLevel serverNeighbor = (ClientSubLevel) neighbor;

                if (!visited.contains(serverNeighbor)) {
                    frontier.add(serverNeighbor);
                }
            }
        }

        return visited;
    }

    /**
     * Draws a sub-level and what touches it, with the light of a diagram
     */
    public static void renderChain(final ClientSubLevel subLevel, final RenderTarget target, final Matrix4fc projection, final Vec3 camera, final Quaternionfc viewRotation, final float partialTicks) {
        if (terrainLightmap == null) {
            terrainLightmap = createDiagramLightmap(0.65f);
            blockEntityLightmap = createDiagramLightmap(1.0f);
        }

        renderGroup(subLevel.getLevel(), getRenderedChain(subLevel), target, projection, camera, viewRotation, partialTicks, true, terrainLightmap.getTextureView(), blockEntityLightmap.getTextureView());
    }

    /**
     * Draws sub-levels with the light of the level
     */
    public static void renderGroup(final ClientLevel level, final Collection<ClientSubLevel> subLevels, final RenderTarget target, final Matrix4fc projection, final Vec3 camera, final Quaternionfc viewRotation, final float partialTicks, final boolean renderPlayers) {
        renderGroup(level, subLevels, target, projection, camera, viewRotation, partialTicks, renderPlayers, null, null);
    }

    /**
     * @param projection   a projection with a depth from -1 to 1, as from {@link Matrix4f#ortho}. The depth in the target is 1 at the near plane and 0 at the far plane.
     * @param viewRotation the rotation from the axes of the world to those of the view
     */
    private static void renderGroup(final ClientLevel level, final Collection<ClientSubLevel> subLevels, final RenderTarget target, final Matrix4fc projection, final Vec3 camera, final Quaternionfc viewRotation, final float partialTicks, final boolean renderPlayers,
                                    @Nullable final GpuTextureView terrainLight, @Nullable final GpuTextureView blockEntityLight) {
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), new Vector4f(), target.getDepthTexture(), 0.0);

        if (subLevels.isEmpty()) {
            return;
        }

        if (projectionBuffer == null) {
            projectionBuffer = new ProjectionMatrixBuffer("simulated sub-levels");
        }

        final Minecraft minecraft = Minecraft.getInstance();
        final GameRenderer gameRenderer = minecraft.gameRenderer;
        final Matrix4f deviceProjection = toDevice(projection);
        final Matrix4f view = new Matrix4f().rotation(viewRotation);

        final var previousFog = RenderSystem.getShaderFog();
        final var previousLights = RenderSystem.getShaderLights();
        final GpuTextureView previousColor = RenderSystem.outputColorTextureOverride;
        final GpuTextureView previousDepth = RenderSystem.outputDepthTextureOverride;

        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(projectionBuffer.getBuffer(deviceProjection), ProjectionType.ORTHOGRAPHIC);
        RenderSystem.setShaderFog(gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
        gameRenderer.lighting().setupFor(Lighting.Entry.LEVEL);
        RenderSystem.getModelViewStack().pushMatrix().set(view);
        RenderSystem.outputColorTextureOverride = target.getColorTextureView();
        RenderSystem.outputDepthTextureOverride = target.getDepthTextureView();
        rendering = true;

        try {
            final SubLevelRenderDispatcher dispatcher = SubLevelRenderDispatcher.get();
            final List<SubLevelRenderState> states = dispatcher.extract(subLevels, camera, null, false);

            lightmapOverride = terrainLight;
            if (!states.isEmpty()) {
                final GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                final SubLevelRenderDispatcher.PreparedTerrain terrain = dispatcher.prepare(states, view);

                for (final ChunkSectionLayerGroup group : ChunkSectionLayerGroup.values()) {
                    terrain.render(group, target.getColorTextureView(), target.getDepthTextureView(), sampler);
                }
            }

            lightmapOverride = blockEntityLight;
            final CameraRenderState cameraState = createCameraState(camera, viewRotation, view, deviceProjection);
            submitBlockEntities(states, cameraState, partialTicks);
            submitEntities(level, subLevels, cameraState, renderPlayers);
            gameRenderer.featureRenderDispatcher().renderAllFeatures(SUBMITS);
        } finally {
            rendering = false;
            lightmapOverride = null;
            RenderSystem.outputColorTextureOverride = previousColor;
            RenderSystem.outputDepthTextureOverride = previousDepth;
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.setShaderLights(previousLights);
            RenderSystem.setShaderFog(previousFog);
            RenderSystem.restoreProjectionMatrix();
        }
    }

    /**
     * The game draws with a reversed depth, for more precision
     */
    private static Matrix4f toDevice(final Matrix4fc projection) {
        final Matrix4f matrix = new Matrix4f();

        if (RenderSystem.getDevice().getDeviceInfo().isZZeroToOne()) {
            matrix.translate(0.0f, 0.0f, 0.5f).scale(1.0f, 1.0f, -0.5f);
        } else {
            matrix.scale(1.0f, 1.0f, -1.0f);
        }
        return matrix.mul(projection);
    }

    private static CameraRenderState createCameraState(final Vec3 camera, final Quaternionfc viewRotation, final Matrix4f view, final Matrix4f projection) {
        final CameraRenderState state = new CameraRenderState();
        state.pos = camera;
        state.blockPos = BlockPos.containing(camera);
        state.initialized = true;
        state.orientation = viewRotation.conjugate(new Quaternionf());
        state.viewRotationMatrix = view;
        state.projectionMatrix = projection;
        return state;
    }

    private static void submitBlockEntities(final List<SubLevelRenderState> states, final CameraRenderState camera, final float partialTicks) {
        final Minecraft minecraft = Minecraft.getInstance();
        final BlockEntityRenderDispatcher dispatcher = minecraft.getBlockEntityRenderDispatcher();

        dispatcher.prepare(camera.pos);
        try {
            for (final SubLevelRenderState state : states) {
                for (final SubLevelSection section : state.sections()) {
                    for (final BlockEntity blockEntity : section.mesh().getBlockEntities()) {
                        if (blockEntity.isRemoved()) {
                            continue;
                        }

                        final BlockEntityRenderState renderState = dispatcher.tryExtractRenderState(blockEntity, partialTicks, null, false, null);
                        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity.getBlockPos());

                        if (renderState != null && subLevel != null) {
                            final PoseStack ms = new PoseStack();
                            SubLevelRenderTransforms.applyBlock(ms, subLevel.renderPose(), camera.pos, renderState.blockPos);
                            dispatcher.submit(renderState, ms, SUBMITS, SubLevelRenderTransforms.localCamera(camera, subLevel.renderPose()));
                        }
                    }
                }
            }
        } finally {
            dispatcher.prepare(minecraft.gameRenderer.mainCamera().position());
        }
    }

    private static void submitEntities(final ClientLevel level, final Collection<ClientSubLevel> subLevels, final CameraRenderState camera, final boolean renderPlayers) {
        final Minecraft minecraft = Minecraft.getInstance();
        final EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();

        for (final ClientSubLevel subLevel : subLevels) {
            for (final Entity entity : level.getEntitiesOfClass(Entity.class, subLevel.getPlot().getBoundingBox().toAABB().inflate(16.0))) {
                if (Sable.HELPER.getContaining(entity) != subLevel && Sable.HELPER.getTrackingOrVehicleSubLevel(entity) != subLevel) {
                    continue;
                }

                if (!renderPlayers && entity instanceof Player) {
                    continue;
                }

                final EntityRenderState state = dispatcher.extractEntity(entity, minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(entity)));
                final Quaternionf orientation = state.getRenderData(EntityRenderTransform.SUB_LEVEL_ORIENTATION);
                final PoseStack ms = new PoseStack();
                ms.translate(state.x - camera.pos.x, state.y - camera.pos.y, state.z - camera.pos.z);

                if (orientation == null) {
                    dispatcher.submit(state, camera, 0.0, 0.0, 0.0, ms, SUBMITS);
                } else {
                    ms.mulPose(orientation);
                    dispatcher.submit(state, SubLevelRenderTransforms.localCamera(camera, camera.pos, new Quaterniond(orientation)), 0.0, 0.0, 0.0, ms, SUBMITS);
                }
            }
        }
    }

    /**
     * A diagram is lit by the light of blocks, and never dark
     */
    private static DynamicTexture createDiagramLightmap(final float brightnessMultiplier) {
        final NativeImage image = new NativeImage(16, 16, false);

        for (int light = 0; light < 16; ++light) {
            final float level = light / 15.0f;
            final float brightness = level / (4.0f - 3.0f * level) * 0.6f + 0.15f;
            final Vector3f color = new Vector3f(
                    brightness,
                    brightness * ((brightness * 0.6f + 0.4f) * 0.6f + 0.4f),
                    brightness * (brightness * brightness * 0.6f + 0.4f));
            clamp(color.lerp(new Vector3f(0.99f, 1.12f, 1.0f), 0.25f));

            color.lerp(new Vector3f(brighten(color.x), brighten(color.y), brighten(color.z)), 0.55f);
            clamp(color.lerp(new Vector3f(0.75f), 0.04f)).mul(brightnessMultiplier);

            for (int sky = 0; sky < 16; ++sky) {
                image.setPixel(light, sky, ARGB.colorFromFloat(1.0f, color.x, color.y, color.z));
            }
        }

        return new DynamicTexture(() -> "Simulated diagram lightmap", image);
    }

    private static float brighten(final float value) {
        final float dark = 1.0f - value;
        return 1.0f - dark * dark * dark * dark;
    }

    private static Vector3f clamp(final Vector3f color) {
        return color.set(Mth.clamp(color.x, 0.0f, 1.0f), Mth.clamp(color.y, 0.0f, 1.0f), Mth.clamp(color.z, 0.0f, 1.0f));
    }
}
