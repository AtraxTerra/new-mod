package dev.ryanhcode.sable.sublevel.render;

import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.SectionPos;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Vector3d;
import org.joml.Vector3dc;

/**
 * A 16x16x16 piece of a sub-level. Only used on the render thread, apart from the compile task itself.
 */
public final class SubLevelSection {

    private static final double RESORT_DISTANCE_SQUARED = 1.0;

    private final SubLevelRenderData renderer;
    private final SectionPos pos;
    private final Vector3d sortOrigin = new Vector3d();

    private SubLevelSectionMesh mesh = SubLevelSectionMesh.EMPTY;
    private boolean compiled;
    private boolean closed;
    private boolean dirty = true;
    private boolean dirtyFromPlayer;
    private int requestedVersion;
    private int uploadedVersion;
    private int skyLightScale = 15;

    SubLevelSection(final SubLevelRenderData renderer, final SectionPos pos) {
        this.renderer = renderer;
        this.pos = pos;
    }

    public SectionPos pos() {
        return this.pos;
    }

    public SubLevelSectionMesh mesh() {
        return this.mesh;
    }

    public boolean isCompiled() {
        return this.compiled;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public boolean isDirtyFromPlayer() {
        return this.dirtyFromPlayer;
    }

    void setDirty(final boolean fromPlayer) {
        this.dirty = true;
        this.dirtyFromPlayer |= fromPlayer;
    }

    /**
     * The shaders of a pack cannot scale the sky light of a sub-level, it is in the vertices: they are built again when it
     * goes under a roof or leaves it.
     */
    void checkSkyLight(final int skyLightScale) {
        final int difference = Math.abs(skyLightScale - this.skyLightScale);

        if (difference > 2 || difference > 0 && (skyLightScale == 0 || skyLightScale == 15)) {
            this.setDirty(false);
        }
    }

    /**
     * @param localCamera the camera in sub-level coordinates
     */
    void compile(final SubLevelSectionCompiler compiler, final RenderRegionCache cache, final Vector3dc localCamera, final boolean sync) {
        final int version = ++this.requestedVersion;
        final var level = this.renderer.getSubLevel().getLevel();
        final RenderSectionRegion region = cache.createRegion(level, this.pos.asLong());
        final var additionalRenderers = ClientHooks.gatherAdditionalRenderers(this.pos.origin(), level);
        final Vector3d camera = new Vector3d(localCamera);
        final VertexSorting sorting = this.createSorting(camera);

        this.dirty = false;
        this.dirtyFromPlayer = false;
        this.skyLightScale = this.renderer.getSubLevel().getLatestSkyLightScale();
        final float skyLight = this.skyLightScale / 15.0f;

        if (sync) {
            this.upload(version, compiler.compile(this.pos, region, sorting, additionalRenderers, skyLight), camera);
        } else {
            SubLevelRenderDispatcher.get().compileAsync(
                    () -> compiler.compile(this.pos, region, sorting, additionalRenderers, skyLight),
                    result -> this.upload(version, result, camera));
        }
    }

    private void upload(final int version, final SubLevelSectionCompiler.Result result, final Vector3dc camera) {
        try (result) {
            // A newer version may be there already
            if (this.closed || version <= this.uploadedVersion) {
                return;
            }

            this.mesh.close();
            this.mesh = SubLevelSectionMesh.upload(result);
            this.uploadedVersion = version;
            this.compiled = true;
            this.sortOrigin.set(camera);
        }
    }

    /**
     * @return if the translucent quads were sorted again
     */
    boolean resort(final Vector3dc localCamera) {
        if (this.mesh.getLayer(net.minecraft.client.renderer.chunk.ChunkSectionLayer.TRANSLUCENT) == null
                || this.sortOrigin.distanceSquared(localCamera) < RESORT_DISTANCE_SQUARED) {
            return false;
        }

        this.sortOrigin.set(localCamera);
        this.mesh.resort(this.createSorting(localCamera));
        return true;
    }

    private VertexSorting createSorting(final Vector3dc camera) {
        return VertexSorting.byDistance(
                (float) (camera.x() - this.pos.minBlockX()),
                (float) (camera.y() - this.pos.minBlockY()),
                (float) (camera.z() - this.pos.minBlockZ()));
    }

    void close() {
        this.closed = true;
        this.mesh.close();
        this.mesh = SubLevelSectionMesh.EMPTY;
    }
}
