package dev.simulated_team.simulated.content.entities.diagram.screen;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.client.render.SimGui;
import dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3dc;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * A drawing of a structure, with one pixel for each pixel of the gui
 */
public class DiagramPicture implements AutoCloseable {

    private static final int STYLE_SIZE = new Std140SizeCalculator().putVec4().putVec4().putVec4().get();
    private static final Identifier PALETTE = Simulated.path("textures/effects/diagram_palette.png");
    private static final Identifier DITHER = Simulated.path("textures/effects/dither.png");

    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
            .withLocation(Simulated.path("pipeline/diagram"))
            .withVertexShader("core/screenquad")
            .withFragmentShader(Simulated.path("core/diagram"))
            .withBindGroupLayout(BindGroupLayout.builder()
                    .withSampler("ColorSampler").withSampler("DepthSampler").withSampler("PaletteSampler").withSampler("DitherSampler")
                    .withUniform("DiagramStyle", UniformType.UNIFORM_BUFFER)
                    .build())
            .build();

    private final RenderTarget input;
    private final RenderTarget output;
    private final GpuBuffer styleBuffer;

    /**
     * @param paletteRow the row of the palette texture, from 0 to 1
     * @param scale      how much of the picture is visible before it fades out
     */
    public record Style(float paletteRow, float scale, int lineColor, int lineShadowColor) {
    }

    public DiagramPicture(final int width, final int height, final Style style) {
        this.input = new TextureTarget("Diagram input", width, height, true, GpuFormat.RGBA8_UNORM);
        this.output = new TextureTarget("Diagram", width, height, false, GpuFormat.RGBA8_UNORM);

        try (final MemoryStack stack = MemoryStack.stackPush()) {
            this.styleBuffer = RenderSystem.getDevice().createBuffer(() -> "Diagram style", GpuBuffer.USAGE_UNIFORM, Std140Builder.onStack(stack, STYLE_SIZE)
                    .putVec4(ARGB.vector4fFromARGB32(ARGB.opaque(style.lineColor)))
                    .putVec4(ARGB.vector4fFromARGB32(ARGB.opaque(style.lineShadowColor)))
                    .putVec4(style.paletteRow, style.scale, 0.0f, 0.0f)
                    .get());
        }
    }

    /**
     * @param orientation the orientation of the view in the structure
     * @param camera      in the coordinates of the world
     */
    public void draw(final ClientSubLevel subLevel, final float partialTicks, final Quaternionfc orientation, final Matrix4fc projection, final Vector3dc camera) {
        final Pose3dc pose = subLevel.renderPose(partialTicks);
        final Quaternionf viewRotation = new Quaternionf(pose.orientation()).mul(orientation).conjugate();
        SimpleSubLevelGroupRenderer.renderChain(subLevel, this.input, projection, JOMLConversion.toMojang(camera), viewRotation, partialTicks);

        final Minecraft minecraft = Minecraft.getInstance();
        final AbstractTexture palette = minecraft.getTextureManager().getTexture(PALETTE);
        final AbstractTexture dither = minecraft.getTextureManager().getTexture(DITHER);
        final GpuSampler clamp = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

        try (final RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Diagram", this.output.getColorTextureView(), Optional.empty())) {
            pass.setPipeline(PIPELINE);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DiagramStyle", this.styleBuffer);
            pass.bindTexture("ColorSampler", this.input.getColorTextureView(), clamp);
            pass.bindTexture("DepthSampler", this.input.getDepthTextureView(), clamp);
            pass.bindTexture("PaletteSampler", palette.getTextureView(), clamp);
            pass.bindTexture("DitherSampler", dither.getTextureView(), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
            pass.draw(3, 1, 0, 0);
        }
    }

    public void render(final GuiGraphicsExtractor graphics) {
        SimGui.quad(graphics, this.output.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST),
                0.0f, 0.0f, this.output.width, this.output.height, 0.0f, 1.0f, 1.0f, 0.0f, -1, -1, -1, -1);
    }

    /**
     * Reads which pixels are drawn. The answer comes later, on the render thread.
     */
    public void readCoverage(final Consumer<Coverage> callback) {
        final int width = this.output.width;
        final int height = this.output.height;
        final int pixelSize = GpuFormat.RGBA8_UNORM.blockSize();
        final GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "Diagram coverage", GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_MAP_READ, (long) width * height * pixelSize);

        RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(this.output.getColorTexture(), buffer, 0L, () -> {
            final boolean[] covered = new boolean[width * height];

            try (final GpuBufferSlice.MappedView view = buffer.map(true, false)) {
                final ByteBuffer data = view.data();
                for (int i = 0; i < covered.length; i++) {
                    covered[i] = data.get(i * pixelSize + 3) != 0;
                }
            }
            buffer.close();
            callback.accept(new Coverage(covered, width, height));
        }, 0);
    }

    @Override
    public void close() {
        this.input.destroyBuffers();
        this.output.destroyBuffers();
        this.styleBuffer.close();
    }

    public record Coverage(boolean[] pixels, int width, int height) {

        /**
         * @return if anything is drawn in an area, with the origin at the top left
         */
        public boolean intersects(final int x, final int y, final int areaWidth, final int areaHeight) {
            for (int row = y; row < y + areaHeight; row++) {
                for (int column = x; column < x + areaWidth; column++) {
                    if (this.pixels[(this.height - 1 - row) * this.width + column]) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
}
