package dev.eriksonn.aeronautics.client.render;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderState;
import dev.ryanhcode.sable.sublevel.render.SubLevelSection;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.IRenderableSection;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3dc;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Draws the shimmer of levitite over its blocks, and the ghosts of the levitite in moving sub-levels
 */
public final class LevititeRenderer {

    private static final Identifier NOISE = Aeronautics.path("textures/special/noise_composed.png");
    /**
     * The noise tiles after this distance
     */
    private static final int POSITION_PERIOD = 10_000;
    private static final int TIME_PERIOD = 100_000;
    private static final int UNUSED_SECTION_FRAMES = 600;

    private static final Long2ObjectMap<CachedSection> SECTIONS = new Long2ObjectOpenHashMap<>();
    private static final List<Draw> GHOSTS = new ArrayList<>();
    private static @Nullable DynamicUniformStorage<LevititeUniforms> uniformStorage;
    private static @Nullable ClientLevel lastLevel;
    private static long frame;

    private static final class CachedSection {
        private final LevititeSection mesh;
        private long lastFrame;

        private CachedSection(final LevititeSection mesh) {
            this.mesh = mesh;
        }
    }

    private record Draw(LevititeSection mesh, LevititeUniforms uniforms) {
    }

    private LevititeRenderer() {
    }

    /**
     * Called when the blocks or the light in a section change
     */
    public static void setDirty(final int x, final int y, final int z) {
        final CachedSection section = SECTIONS.remove(SectionPos.asLong(x, y, z));

        if (section != null) {
            section.mesh.close();
        }
    }

    public static void clear() {
        SECTIONS.values().forEach(section -> section.mesh.close());
        SECTIONS.clear();
        GHOSTS.clear();
    }

    private static LevititeSection getSection(final ClientLevel level, final SectionPos pos, final boolean inSubLevel) {
        CachedSection section = SECTIONS.get(pos.asLong());

        if (section == null) {
            section = new CachedSection(LevititeSection.build(level, pos, inSubLevel));
            SECTIONS.put(pos.asLong(), section);
        }

        section.lastFrame = frame;
        return section.mesh;
    }

    private static void beginFrame(final ClientLevel level) {
        if (level != lastLevel) {
            clear();
            lastLevel = level;
        }

        if (uniformStorage != null) {
            uniformStorage.endFrame();
        }

        GHOSTS.clear();

        if (++frame % UNUSED_SECTION_FRAMES == 0) {
            SECTIONS.values().removeIf(section -> {
                final boolean unused = frame - section.lastFrame > UNUSED_SECTION_FRAMES;
                if (unused) {
                    section.mesh.close();
                }
                return unused;
            });
        }
    }

    /**
     * Called after the opaque blocks
     */
    public static void renderBlocks(final Iterable<? extends IRenderableSection> visibleSections, final Vec3 camera, final Matrix4fc viewMatrix) {
        final Minecraft minecraft = Minecraft.getInstance();
        final ClientLevel level = minecraft.level;

        if (level == null) {
            clear();
            return;
        }

        beginFrame(level);

        final float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        final float time = level.getGameTime() % TIME_PERIOD + partialTick;
        final boolean zeroToOneDepth = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
        final Matrix4f view = new Matrix4f(viewMatrix);
        final List<Draw> draws = new ArrayList<>();
        final LevititeUniforms.Pose levelPose = new LevititeUniforms.Pose(new Matrix4f(), new Vector3f(), level.cardinalLighting(), 1.0f, false);
        final LevititeMotion.Frame still = LevititeMotion.still();

        visibleSections.forEach(section -> {
            final BlockPos origin = section.getRenderOrigin();
            final LevititeSection mesh = getSection(level, SectionPos.of(origin), false);

            if (!mesh.isEmpty()) {
                draws.add(new Draw(mesh, new LevititeUniforms(view, levelPose, still,
                        new Vector3f((float) (origin.getX() - camera.x), (float) (origin.getY() - camera.y), (float) (origin.getZ() - camera.z)),
                        new Vector3f(origin.getX() % POSITION_PERIOD, origin.getY() % POSITION_PERIOD, origin.getZ() % POSITION_PERIOD),
                        time, 0, zeroToOneDepth)));
            }
        });

        for (final SubLevelRenderState state : SubLevelRenderDispatcher.get().getVisibleSubLevels()) {
            addSubLevel(level, state, view, time, partialTick, zeroToOneDepth, draws);
        }

        final RenderTarget target = minecraft.gameRenderer.mainRenderTarget();
        draw(AeroRenderPipelines.LEVITITE, draws, target, true);
    }

    private static void addSubLevel(final ClientLevel level, final SubLevelRenderState state, final Matrix4f view, final float time, final float partialTick, final boolean zeroToOneDepth, final List<Draw> draws) {
        LevititeUniforms.Pose pose = null;
        LevititeMotion.Frame motion = null;
        Vector3dc rotationPoint = null;
        boolean ghosts = false;

        for (final SubLevelSection section : state.sections()) {
            final SectionPos pos = section.pos();
            final LevititeSection mesh = getSection(level, pos, true);

            if (mesh.isEmpty()) {
                continue;
            }

            if (pose == null) {
                if (!(Sable.HELPER.getContaining(level, pos.x(), pos.z()) instanceof final ClientSubLevel subLevel)) {
                    return;
                }

                final Pose3dc subLevelPose = subLevel.renderPose();
                final LevititeMotion subLevelMotion = LevititeMotion.of(subLevel);
                rotationPoint = subLevelPose.rotationPoint();
                motion = subLevelMotion.frame(subLevelPose, partialTick);
                ghosts = subLevelMotion.hasGhosts();
                pose = new LevititeUniforms.Pose(state.transform(),
                        new Vector3f((float) (subLevelPose.position().x() % POSITION_PERIOD), (float) (subLevelPose.position().y() % POSITION_PERIOD), (float) (subLevelPose.position().z() % POSITION_PERIOD)),
                        state.faces(), state.skyLightScale(), state.disableFog());
            }

            final Draw draw = new Draw(mesh, new LevititeUniforms(view, pose, motion,
                    new Vector3f(pos.minBlockX() - state.originX(), pos.minBlockY() - state.originY(), pos.minBlockZ() - state.originZ()),
                    new Vector3f((float) (pos.minBlockX() - rotationPoint.x()), (float) (pos.minBlockY() - rotationPoint.y()), (float) (pos.minBlockZ() - rotationPoint.z())),
                    time, 0, zeroToOneDepth));
            draws.add(draw);

            if (ghosts) {
                GHOSTS.add(draw);
            }
        }
    }

    /**
     * Called after everything else in the level
     */
    public static void renderGhosts() {
        if (GHOSTS.isEmpty()) {
            return;
        }

        final List<Draw> draws = new ArrayList<>(GHOSTS.size() * 2);
        GHOSTS.forEach(draw -> draws.add(new Draw(draw.mesh, draw.uniforms.withLayer(1))));
        GHOSTS.forEach(draw -> draws.add(new Draw(draw.mesh, draw.uniforms.withLayer(-1))));
        GHOSTS.clear();
        draw(AeroRenderPipelines.LEVITITE_GHOST, draws, Minecraft.getInstance().gameRenderer.mainRenderTarget(), false);
    }

    /**
     * @param attachDepth if the depth of the target gets tested, rather than read by the shader
     */
    private static void draw(final RenderPipeline pipeline, final List<Draw> draws, final RenderTarget target, final boolean attachDepth) {
        if (draws.isEmpty()) {
            return;
        }

        if (uniformStorage == null) {
            uniformStorage = new DynamicUniformStorage<>("Levitite UBO", LevititeUniforms.SIZE, 16);
        }

        final Minecraft minecraft = Minecraft.getInstance();
        final GpuBufferSlice[] uniforms = uniformStorage.writeUniforms(draws.stream().map(Draw::uniforms).toArray(LevititeUniforms[]::new));
        final RenderSystem.AutoStorageIndexBuffer sequentialIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        final GpuBuffer indices = sequentialIndices.getBuffer(draws.stream().mapToInt(draw -> draw.mesh.indexCount()).max().orElseThrow());
        final IndexType indexType = sequentialIndices.type();

        try (final RenderPass pass = attachDepth
                ? RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Levitite", target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())
                : RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Levitite ghosts", target.getColorTextureView(), Optional.empty())) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.bindTexture("Sampler0", minecraft.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView(), minecraft.levelRenderer.chunkLayerSampler);
            pass.bindTexture("Sampler2", minecraft.gameRenderer.lightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.bindTexture("NoiseSampler", minecraft.getTextureManager().getTexture(NOISE).getTextureView(), RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));

            if (!attachDepth) {
                pass.bindTexture("SceneDepthSampler", target.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            }

            for (int i = 0; i < uniforms.length; i++) {
                final LevititeSection mesh = draws.get(i).mesh;
                pass.setUniform("Levitite", uniforms[i]);
                pass.setVertexBuffer(0, mesh.vertices().slice());
                pass.setIndexBuffer(indices, indexType);
                pass.drawIndexed(mesh.indexCount(), 1, 0, 0, 0);
            }
        }
    }
}
