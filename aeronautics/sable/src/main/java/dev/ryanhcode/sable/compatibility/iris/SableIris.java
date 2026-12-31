package dev.ryanhcode.sable.compatibility.iris;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderState;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.core.BlockPos;
import net.neoforged.fml.ModList;
import org.joml.Matrix4fc;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Sub-levels under a shader pack of Iris.
 * <p>
 * Iris replaces the programs of the game by those of the pack, and has none for the pipelines of a mod: what they draw is
 * lost. So with a pack, sub-levels are built in the vertex format of the packs and drawn with the pipelines of the moving
 * blocks of the game, which every pack has programs for, in the world and in its shadow map.
 * <p>
 * This class is safe to use without Iris.
 */
public final class SableIris {

    private static final boolean LOADED = ModList.get() != null && ModList.get().isLoaded("iris");

    private SableIris() {
    }

    public static boolean isLoaded() {
        return LOADED;
    }

    public static boolean isPackInUse() {
        return LOADED && IrisSubLevels.isPackInUse();
    }

    public static void init() {
        if (LOADED) {
            IrisSubLevels.init();
        }
    }

    /**
     * Iris extends the vertices of any thread while the level renders. The sections are built on other threads, in the plain
     * format, and extended afterwards.
     */
    public static void setPlainVertices(final boolean plain) {
        if (LOADED) {
            IrisSubLevels.setPlainVertices(plain);
        }
    }

    /**
     * The own pipelines of the sub-levels, for sections in the vertex format of the packs: what a pack does not draw, like
     * the pictures of the diagrams, still uses them.
     */
    public static RenderPipeline getPipeline(final ChunkSectionLayer layer) {
        return IrisSubLevels.PIPELINES.get(layer);
    }

    /**
     * Copies quads from the block format of the game to the one of the packs.
     *
     * @param origin   the first block of the section
     * @param skyLight how much of its own sky light the sub-level gets, from 0 to 1
     * @return a buffer to free with MemoryUtil
     */
    public static ByteBuffer extend(final ByteBuffer vertices, final int count, final BlockAndTintGetter region, final BlockPos origin, final float skyLight) {
        return IrisSubLevels.extend(vertices, count, region, origin, skyLight);
    }

    public static void render(final List<SubLevelRenderState> states, final ChunkSectionLayerGroup group, final Matrix4fc view, final GpuTextureView color, final GpuTextureView depth, final GpuSampler sampler) {
        IrisSubLevels.render(states, group, view, color, depth, sampler);
    }
}
