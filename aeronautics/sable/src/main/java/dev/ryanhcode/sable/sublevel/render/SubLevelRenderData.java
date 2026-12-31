package dev.ryanhcode.sable.sublevel.render;

import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.core.SectionPos;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Collection;

/**
 * The compiled sections of a {@link ClientSubLevel}.
 */
public final class SubLevelRenderData implements AutoCloseable {

    /**
     * The time that one frame may spend on the first build of sections. Without it, the blocks of a structure that
     * was just assembled would be gone from the world for a few frames before they appear in the sub-level.
     */
    private static final long FIRST_BUILD_BUDGET_NANOS = 10_000_000L;

    private final ClientSubLevel subLevel;
    private final Long2ObjectMap<SubLevelSection> sections = new Long2ObjectOpenHashMap<>();

    public SubLevelRenderData(final ClientSubLevel subLevel) {
        this.subLevel = subLevel;
        this.resize();
    }

    /**
     * Matches the sections to the bounds of the plot.
     */
    public void resize() {
        final BoundingBox3ic bounds = this.subLevel.getPlot().getBoundingBox();

        if (bounds == null || bounds.equals(BoundingBox3i.EMPTY) || bounds.volume() <= 0.0) {
            this.close();
            return;
        }

        final int minX = bounds.minX() >> 4, minY = bounds.minY() >> 4, minZ = bounds.minZ() >> 4;
        final int maxX = bounds.maxX() >> 4, maxY = bounds.maxY() >> 4, maxZ = bounds.maxZ() >> 4;

        this.sections.values().removeIf(section -> {
            final SectionPos pos = section.pos();
            final boolean outside = pos.x() < minX || pos.x() > maxX || pos.y() < minY || pos.y() > maxY || pos.z() < minZ || pos.z() > maxZ;

            if (outside) {
                section.close();
            }
            return outside;
        });

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    final SectionPos pos = SectionPos.of(x, y, z);
                    this.sections.computeIfAbsent(pos.asLong(), key -> new SubLevelSection(this, pos));
                }
            }
        }
    }

    /**
     * Forces all sections to rebuild.
     */
    public void rebuild() {
        for (final SubLevelSection section : this.sections.values()) {
            section.setDirty(false);
        }
    }

    /**
     * Checks if a section in global section coordinates is compiled. Sections out of bounds have nothing to compile.
     */
    public boolean isSectionCompiled(final int x, final int y, final int z) {
        final SubLevelSection section = this.sections.get(SectionPos.asLong(x, y, z));
        return section == null ? !this.sections.isEmpty() : section.isCompiled();
    }

    /**
     * Sets a section in global section coordinates as dirty.
     */
    public void setDirty(final int x, final int y, final int z, final boolean playerChanged) {
        final SubLevelSection section = this.sections.get(SectionPos.asLong(x, y, z));

        if (section != null) {
            section.setDirty(playerChanged);
        }
    }

    /**
     * Compiles all dirty sections.
     *
     * @param localCamera the camera in sub-level coordinates
     */
    void compileSections(final SubLevelSectionCompiler compiler, final PrioritizeChunkUpdates updates, final RenderRegionCache cache, final Vector3dc localCamera) {
        final long start = System.nanoTime();
        final int skyLightScale = compiler.isExtended() ? this.subLevel.getLatestSkyLightScale() : 15;

        for (final SubLevelSection section : this.sections.values()) {
            if (compiler.isExtended()) {
                section.checkSkyLight(skyLightScale);
            }

            if (!section.isDirty()) {
                continue;
            }

            final boolean sync;
            if (!section.isCompiled()) {
                sync = System.nanoTime() - start < FIRST_BUILD_BUDGET_NANOS;
            } else {
                sync = switch (updates) {
                    case NONE -> false;
                    case PLAYER_AFFECTED -> section.isDirtyFromPlayer();
                    case NEARBY -> section.isDirtyFromPlayer()
                            || localCamera.distanceSquared(section.pos().minBlockX() + 8, section.pos().minBlockY() + 8, section.pos().minBlockZ() + 8) < 768.0;
                };
            }

            section.compile(compiler, cache, localCamera, sync);
        }
    }

    public Collection<SubLevelSection> getSections() {
        return this.sections.values();
    }

    public ClientSubLevel getSubLevel() {
        return this.subLevel;
    }

    public Matrix4f getTransformation(final double camX, final double camY, final double camZ) {
        return this.getTransformation(camX, camY, camZ, new Matrix4f());
    }

    /**
     * @return the transformation from coordinates relative to the rotation point to camera-relative coordinates
     */
    public Matrix4f getTransformation(final double camX, final double camY, final double camZ, final Matrix4f store) {
        final Pose3dc pose = this.subLevel.renderPose();
        final Vector3dc pos = pose.position();
        final Vector3dc scale = pose.scale();

        return store.identity()
                .translate((float) (pos.x() - camX), (float) (pos.y() - camY), (float) (pos.z() - camZ))
                .rotate(new Quaternionf(pose.orientation()))
                .scale((float) scale.x(), (float) scale.y(), (float) scale.z());
    }

    public Vector3d getChunkOffset() {
        return this.getChunkOffset(new Vector3d());
    }

    public Vector3d getChunkOffset(final Vector3d dest) {
        return this.subLevel.renderPose().rotationPoint().negate(dest);
    }

    @Override
    public void close() {
        this.sections.values().forEach(SubLevelSection::close);
        this.sections.clear();
    }
}
