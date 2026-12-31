package dev.ryanhcode.sable.sublevel.render;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.ClientSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.compatibility.iris.SableIris;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.water_occlusion.WaterOcclusionContainer;
import dev.ryanhcode.sable.sublevel.water_occlusion.WaterOcclusionRegion;
import net.minecraft.CrashReport;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Queue;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Compiles, extracts and draws the terrain and block entities of sub-levels.
 */
public final class SubLevelRenderDispatcher {

    private static final SubLevelRenderDispatcher INSTANCE = new SubLevelRenderDispatcher();
    private static final double SECTION_RADIUS = Math.sqrt(3.0) * 8.0;
    private static final int MAX_RESORTS_PER_FRAME = 8;
    private static final double SHADOW_DISTANCE = 192.0;

    private final Queue<Runnable> uploads = new ConcurrentLinkedQueue<>();
    private @Nullable SubLevelSectionCompiler compiler;
    private @Nullable DynamicUniformStorage<SubLevelRenderState> uniforms;
    private DepthTint.@Nullable Provider depthTint;
    private List<SubLevelRenderState> states = List.of();
    private @Nullable PreparedTerrain prepared;
    private int visibleSections;
    private int totalSections;
    private boolean globalBlockEntitiesExtracted;

    private SubLevelRenderDispatcher() {
    }

    public static SubLevelRenderDispatcher get() {
        return INSTANCE;
    }

    /**
     * Sets what tints the sub-levels in the level by their height.
     */
    public void setDepthTint(final DepthTint.@Nullable Provider provider) {
        this.depthTint = provider;
    }

    /**
     * Drops everything that depends on the models or the video settings.
     */
    public void rebuild(@Nullable final ClientLevel level) {
        this.compiler = null;

        if (level != null && SubLevelContainer.getContainer(level) instanceof final ClientSubLevelContainer container) {
            for (final ClientSubLevel subLevel : container.getAllSubLevels()) {
                if (subLevel.getRenderData() != null) {
                    subLevel.getRenderData().rebuild();
                }
            }
        }
    }

    void compileAsync(final Supplier<SubLevelSectionCompiler.Result> task, final Consumer<SubLevelSectionCompiler.Result> upload) {
        Util.backgroundExecutor().execute(() -> {
            try {
                final SubLevelSectionCompiler.Result result = task.get();
                this.uploads.add(() -> upload.accept(result));
            } catch (final Throwable t) {
                Minecraft.getInstance().delayCrash(CrashReport.forThrowable(t, "Compiling sub-level section"));
            }
        });
    }

    /**
     * Prepares a frame of the level. Block entities are added to the state of the level.
     */
    public void extract(final ClientLevel level, final Camera camera, final Frustum frustum, final LevelRenderState output, final float partialTick) {
        this.prepared = null;
        this.visibleSections = 0;
        this.totalSections = 0;

        if (this.uniforms != null) {
            this.uniforms.endFrame();
        }

        for (Runnable upload = this.uploads.poll(); upload != null; upload = this.uploads.poll()) {
            upload.run();
        }

        if (!(SubLevelContainer.getContainer(level) instanceof final ClientSubLevelContainer container)) {
            this.states = List.of();
            return;
        }

        final ProfilerFiller profiler = Profiler.get();
        profiler.push("sub_levels");
        this.states = this.extract(container.getAllSubLevels(), camera.position(), frustum, true);

        profiler.push("block_entities");
        for (final SubLevelRenderState state : this.states) {
            for (final SubLevelSection section : state.sections()) {
                for (final BlockEntity blockEntity : section.mesh().getBlockEntities()) {
                    final BlockEntityRenderState renderState = this.extractBlockEntity(level, blockEntity, state, frustum, partialTick);

                    if (renderState != null) {
                        output.blockEntityRenderStates.add(renderState);
                    }
                }
            }
        }

        if (!this.globalBlockEntitiesExtracted) {
            this.extractGlobalBlockEntities(level, frustum, output, partialTick);
        }
        this.globalBlockEntitiesExtracted = false;
        profiler.pop();
        profiler.pop();
    }

    /**
     * Told when the level goes through the block entities that render off-screen, those of the plots included.
     */
    public void onGlobalBlockEntitiesExtracted() {
        this.globalBlockEntitiesExtracted = true;
    }

    /**
     * Block entities that render off-screen are in no section, the level keeps them in a list of its own. Sodium does not
     * use that list: it finds them in its sections, and the plots have none there.
     */
    private void extractGlobalBlockEntities(final ClientLevel level, final Frustum frustum, final LevelRenderState output, final float partialTick) {
        final BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        final Iterator<BlockEntity> iterator = level.getGloballyRenderedBlockEntities().iterator();

        while (iterator.hasNext()) {
            final BlockEntity blockEntity = iterator.next();

            if (blockEntity.isRemoved()) {
                iterator.remove();
                continue;
            }

            if (Sable.HELPER.getContainingClient(blockEntity) == null) {
                continue;
            }

            final BlockEntityRenderState renderState = dispatcher.tryExtractRenderState(blockEntity, partialTick, null, true, frustum);

            if (renderState != null) {
                output.blockEntityRenderStates.add(renderState);
            }
        }
    }

    private @Nullable BlockEntityRenderState extractBlockEntity(final ClientLevel level, final BlockEntity blockEntity, final SubLevelRenderState state, final Frustum frustum, final float partialTick) {
        if (blockEntity.isRemoved()) {
            return null;
        }

        final BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        final BlockPos pos = blockEntity.getBlockPos();
        final SortedSet<BlockDestructionProgress> destruction = level.destructionProgress().get(pos.asLong());
        ModelFeatureRenderer.CrumblingOverlay breakProgress = null;

        if (destruction != null && !destruction.isEmpty()) {
            final PoseStack poseStack = new PoseStack();
            poseStack.mulPose(state.transform());
            poseStack.translate(pos.getX() - state.originX(), pos.getY() - state.originY(), pos.getZ() - state.originZ());
            breakProgress = new ModelFeatureRenderer.CrumblingOverlay(destruction.last().getProgress(), poseStack.last());
        }

        return dispatcher.tryExtractRenderState(blockEntity, partialTick, breakProgress, false, frustum);
    }

    /**
     * Compiles the dirty sections of sub-levels and collects what is visible.
     *
     * @param frustum        the frustum to test, or null to take all sections
     * @param dynamicShading if the effects of the world apply: the shading of the faces by their direction, and the tint
     */
    public List<SubLevelRenderState> extract(final Iterable<ClientSubLevel> subLevels, final Vec3 camera, @Nullable final Frustum frustum, final boolean dynamicShading) {
        final Minecraft minecraft = Minecraft.getInstance();
        final PrioritizeChunkUpdates updates = minecraft.options.prioritizeChunkUpdates().get();
        final RenderRegionCache regionCache = new RenderRegionCache();
        final List<SubLevelRenderState> states = new ArrayList<>();
        int resorts = 0;

        if (this.compiler != null && this.compiler.isExtended() != SableIris.isPackInUse()) {
            this.rebuild(minecraft.level);
        }

        if (this.compiler == null) {
            this.compiler = new SubLevelSectionCompiler(minecraft);
        }

        for (final ClientSubLevel subLevel : subLevels) {
            final SubLevelRenderData data = subLevel.getRenderData();

            if (data == null) {
                continue;
            }

            final Pose3dc pose = subLevel.renderPose();
            final Vector3d localCamera = pose.transformPositionInverse(JOMLConversion.toJOML(camera));
            data.compileSections(this.compiler, updates, regionCache, localCamera);

            final Vector3dc scale = pose.scale();
            final double radius = SECTION_RADIUS * Math.max(Math.abs(scale.x()), Math.max(Math.abs(scale.y()), Math.abs(scale.z())));
            final Vector3d center = new Vector3d();
            final List<SubLevelSection> sections = new ArrayList<>();

            for (final SubLevelSection section : data.getSections()) {
                this.totalSections++;

                if (section.mesh().isEmpty() && section.mesh().getBlockEntities().isEmpty()) {
                    continue;
                }

                if (frustum != null) {
                    center.set(section.pos().minBlockX() + 8, section.pos().minBlockY() + 8, section.pos().minBlockZ() + 8);
                    pose.transformPosition(center);

                    if (!frustum.isVisible(new AABB(center.x - radius, center.y - radius, center.z - radius, center.x + radius, center.y + radius, center.z + radius))) {
                        continue;
                    }
                }

                if (frustum != null && resorts < MAX_RESORTS_PER_FRAME && section.resort(localCamera)) {
                    resorts++;
                }
                sections.add(section);
            }

            if (sections.isEmpty()) {
                continue;
            }

            this.visibleSections += sections.size();
            sections.sort(Comparator.comparingDouble(section -> localCamera.distanceSquared(section.pos().minBlockX() + 8, section.pos().minBlockY() + 8, section.pos().minBlockZ() + 8)));

            final DepthTint tint = dynamicShading && this.depthTint != null ? this.depthTint.get(subLevel.getLevel()) : null;
            final Vector3dc rotationPoint = pose.rotationPoint();
            final int originX = Mth.floor(rotationPoint.x());
            final int originY = Mth.floor(rotationPoint.y());
            final int originZ = Mth.floor(rotationPoint.z());
            final Matrix4f transform = data.getTransformation(camera.x, camera.y, camera.z)
                    .translate((float) (originX - rotationPoint.x()), (float) (originY - rotationPoint.y()), (float) (originZ - rotationPoint.z()));

            states.add(new SubLevelRenderState(
                    transform, originX, originY, originZ,
                    dynamicShading ? subLevel.getLevel().cardinalLighting() : net.minecraft.world.level.CardinalLighting.DEFAULT,
                    subLevel.getLatestSkyLightScale() / 15.0f,
                    isCameraInHull(subLevel, camera),
                    tint == null ? 0.0f : (float) (tint.startY() - camera.y),
                    tint,
                    sections));
        }

        // Far sub-levels first, for the translucent layer
        states.sort(Comparator.comparingDouble(state -> -state.transform().getTranslation(new org.joml.Vector3f()).lengthSquared()));
        return states;
    }

    /**
     * The sub-levels that a shader pack draws in its shadow map: those around, even behind the camera.
     */
    public List<SubLevelRenderState> extractShadows(final Vec3 camera) {
        final ClientLevel level = Minecraft.getInstance().level;

        if (level == null || !(SubLevelContainer.getContainer(level) instanceof final ClientSubLevelContainer container)) {
            return List.of();
        }

        final int visible = this.visibleSections;
        final int total = this.totalSections;
        final List<ClientSubLevel> around = new ArrayList<>();

        for (final ClientSubLevel subLevel : container.getAllSubLevels()) {
            if (subLevel.renderPose().position().distanceSquared(camera.x, camera.y, camera.z) < SHADOW_DISTANCE * SHADOW_DISTANCE) {
                around.add(subLevel);
            }
        }

        final List<SubLevelRenderState> result = around.isEmpty() ? List.of() : this.extract(around, camera, null, false);
        this.visibleSections = visible;
        this.totalSections = total;
        return result;
    }

    /**
     * Inside an occluded hull the camera has the fog of the water around it, which must not apply to the hull itself.
     */
    private static boolean isCameraInHull(final ClientSubLevel subLevel, final Vec3 camera) {
        final WaterOcclusionContainer<?> container = WaterOcclusionContainer.getContainer(subLevel.getLevel());

        if (container == null) {
            return false;
        }

        final WaterOcclusionRegion region = container.getOccludingRegion(camera);
        return region != null && Sable.HELPER.getContaining(subLevel.getLevel(), region.getVolume().getMinBlockPos()) == subLevel;
    }

    /**
     * Writes the uniforms of the sub-levels. The result is valid for the current frame.
     */
    public PreparedTerrain prepare(final List<SubLevelRenderState> states, final Matrix4fc view) {
        final GpuTextureView atlas = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView();
        final Matrix4f viewCopy = new Matrix4f(view);
        final List<DynamicUniforms.ChunkSectionInfo> sectionInfos = new ArrayList<>();
        int maxSequentialIndices = 0;

        for (final SubLevelRenderState state : states) {
            for (final SubLevelSection section : state.sections()) {
                sectionInfos.add(new DynamicUniforms.ChunkSectionInfo(viewCopy,
                        section.pos().minBlockX() - state.originX(),
                        section.pos().minBlockY() - state.originY(),
                        section.pos().minBlockZ() - state.originZ(),
                        1.0f, atlas.getWidth(0), atlas.getHeight(0)));

                for (final ChunkSectionLayer layer : ChunkSectionLayer.values()) {
                    final SubLevelSectionMesh.Layer geometry = section.mesh().getLayer(layer);

                    if (geometry != null && geometry.indexBuffer() == null) {
                        maxSequentialIndices = Math.max(maxSequentialIndices, geometry.indexCount());
                    }
                }
            }
        }

        if (this.uniforms == null) {
            this.uniforms = new DynamicUniformStorage<>("Sub-level UBO", SubLevelRenderState.UBO_SIZE, 16);
        }

        return new PreparedTerrain(states, atlas,
                this.uniforms.writeUniforms(states.toArray(SubLevelRenderState[]::new)),
                RenderSystem.getDynamicUniforms().writeChunkSections(sectionInfos.toArray(DynamicUniforms.ChunkSectionInfo[]::new)),
                maxSequentialIndices);
    }

    /**
     * Draws the sub-levels of the level into the target of a vanilla layer group.
     */
    public void renderLevel(final ChunkSectionLayerGroup group, final Matrix4fc view) {
        if (this.states.isEmpty()) {
            return;
        }

        final RenderTarget target = group.outputTarget();

        if (SableIris.isPackInUse()) {
            SableIris.render(this.states, group, view, target.getColorTextureView(), target.getDepthTextureView(), Minecraft.getInstance().levelRenderer.chunkLayerSampler);
            return;
        }

        if (this.prepared == null) {
            this.prepared = this.prepare(this.states, view);
        }

        this.prepared.render(group, target.getColorTextureView(), target.getDepthTextureView(), Minecraft.getInstance().levelRenderer.chunkLayerSampler);
    }

    /**
     * What is drawn of the sub-levels in the current frame of the level
     */
    public List<SubLevelRenderState> getVisibleSubLevels() {
        return this.states;
    }

    public void addDebugInfo(final Consumer<String> consumer) {
        consumer.accept("Sub-level sections: %d/%d".formatted(this.visibleSections, this.totalSections));
    }

    /**
     * Frees the uniform buffers and forgets the last frame.
     */
    public void clear() {
        this.states = List.of();
        this.prepared = null;
    }

    public record PreparedTerrain(List<SubLevelRenderState> states, GpuTextureView atlas, GpuBufferSlice[] subLevelUniforms, GpuBufferSlice[] sectionUniforms, int maxSequentialIndices) {

        public void render(final ChunkSectionLayerGroup group, final GpuTextureView color, final GpuTextureView depth, final GpuSampler sampler) {
            final RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            final GpuBuffer sequentialIndices = this.maxSequentialIndices == 0 ? null : sequential.getBuffer(this.maxSequentialIndices);
            final IndexType sequentialType = this.maxSequentialIndices == 0 ? null : sequential.type();

            try (final RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                    .createRenderPass(() -> "Sub-levels " + group.label(), color, Optional.empty(), depth, OptionalDouble.empty())) {
                final boolean extended = SableIris.isPackInUse();

                for (final ChunkSectionLayer layer : group.layers()) {
                    pass.setPipeline(extended ? SableIris.getPipeline(layer) : SubLevelRenderPipelines.get(layer));
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.bindTexture("Sampler0", this.atlas, sampler);
                    pass.bindTexture("Sampler2", Minecraft.getInstance().gameRenderer.lightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));

                    int firstSection = 0;
                    for (int i = 0; i < this.states.size(); i++) {
                        final List<SubLevelSection> sections = this.states.get(i).sections();
                        pass.setUniform(SubLevelRenderPipelines.SUB_LEVEL_UNIFORM, this.subLevelUniforms[i]);

                        for (int j = 0; j < sections.size(); j++) {
                            // Sections are sorted from near to far
                            final int index = layer.translucent() ? sections.size() - 1 - j : j;
                            final SubLevelSectionMesh.Layer geometry = sections.get(index).mesh().getLayer(layer);

                            if (geometry == null || sections.get(index).mesh().isExtended() != extended) {
                                continue;
                            }

                            pass.setUniform("ChunkSection", this.sectionUniforms[firstSection + index]);
                            pass.setVertexBuffer(0, geometry.vertexBuffer().slice());

                            if (geometry.indexBuffer() != null) {
                                pass.setIndexBuffer(geometry.indexBuffer(), geometry.indexType());
                            } else {
                                pass.setIndexBuffer(sequentialIndices, sequentialType);
                            }
                            pass.drawIndexed(geometry.indexCount(), 1, 0, 0, 0);
                        }

                        firstSection += sections.size();
                    }
                }
            }
        }
    }
}
