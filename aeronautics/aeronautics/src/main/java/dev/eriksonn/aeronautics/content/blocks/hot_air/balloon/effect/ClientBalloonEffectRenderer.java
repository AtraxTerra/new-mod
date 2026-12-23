package dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.effect;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.client.render.AeroRenderPipelines;
import dev.eriksonn.aeronautics.config.AeroConfig;
import dev.eriksonn.aeronautics.content.blocks.hot_air.BlockEntityLiftingGasProvider;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.Balloon;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.ClientBalloon;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map.BalloonMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Lights the inside of the balloons that are filled with hot air
 */
public class ClientBalloonEffectRenderer {

    private static final Identifier SIDE_TEXTURE = Aeronautics.path("textures/special/heat_overlay.png");
    private static final Identifier TOP_TEXTURE = Aeronautics.path("textures/special/lava_still.png");
    private static final float BRIGHTNESS = 0.85f;
    /**
     * In blocks. The scroll of the slower faces, 0.6 times as fast, repeats after it as well
     */
    private static final int SCROLL_PERIOD = 100;

    @Nullable
    private static RenderTarget hotAir;
    @Nullable
    private static RenderTarget scene;
    @Nullable
    private static DynamicUniformStorage<Uniforms> uniformStorage;

    private record Uniforms(Matrix4f transform, float scroll, float cutoffY) implements DynamicUniformStorage.DynamicUniform {
        private static final int SIZE = new Std140SizeCalculator().putMat4f().putVec4().get();

        @Override
        public void write(final ByteBuffer buffer) {
            Std140Builder.intoBuffer(buffer).putMat4f(this.transform).putVec4(this.scroll, this.cutoffY, BRIGHTNESS, 0.0f);
        }
    }

    private record Draw(GpuBuffer buffer, int indexCount, Uniforms uniforms) {
    }

    /**
     * Called after the opaque blocks
     */
    public static void render(final Vec3 camera, final Matrix4fc view) {
        final Minecraft minecraft = Minecraft.getInstance();
        final ClientLevel level = minecraft.level;

        if (level == null || !AeroConfig.client().enableHotAirRendering.get() || BalloonMap.MAP.get(level).isEmpty()) {
            freeTargets();
            return;
        }

        final List<Draw> draws = collect(BalloonMap.MAP.get(level), camera, view, level.getGameTime() + (double) minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));

        if (draws.isEmpty()) {
            return;
        }

        final RenderTarget main = minecraft.gameRenderer.mainRenderTarget();

        if (hotAir == null || scene == null || hotAir.width != main.width || hotAir.height != main.height) {
            freeTargets();
            hotAir = new TextureTarget("Hot air", main.width, main.height, true, GpuFormat.RGBA8_UNORM);
            scene = new TextureTarget("Scene behind hot air", main.width, main.height, false, main.getColorTexture().getFormat());
        }

        drawBalloons(draws, hotAir);
        blend(main, hotAir, scene);
    }

    private static List<Draw> collect(final BalloonMap balloons, final Vec3 camera, final Matrix4fc view, final double ticks) {
        final List<Draw> draws = new ArrayList<>();
        final float scroll = (float) (-(ticks / 20.0) % SCROLL_PERIOD);

        for (final Balloon balloon : balloons.getBalloons()) {
            final HeatedCulledRenderRegion region = ((ClientBalloon) balloon).getRenderRegion();
            final GpuBuffer buffer = region == null ? null : region.getBuffer();

            if (buffer == null) {
                continue;
            }

            // The heaters should all predict the same volume
            float filled = 0.0f;
            for (final BlockEntityLiftingGasProvider heater : balloon.getHeaters()) {
                filled = Math.max(filled, (float) heater.getClientPredictedVolume() / balloon.getCapacity());
            }

            final float cutoffY = (1.0f - Mth.clamp(filled, 0.0f, 1.0f)) * (balloon.getHeight() + 1.0f);
            draws.add(new Draw(buffer, region.getIndexCount(), new Uniforms(region.getTransform(view, camera), scroll, cutoffY)));
        }

        return draws;
    }

    private static void drawBalloons(final List<Draw> draws, final RenderTarget target) {
        if (uniformStorage == null) {
            uniformStorage = new DynamicUniformStorage<>("Hot air UBO", Uniforms.SIZE, 4);
        } else {
            uniformStorage.endFrame();
        }

        final TextureManager textures = Minecraft.getInstance().getTextureManager();
        final GpuSampler repeat = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
        final GpuBufferSlice[] uniforms = uniformStorage.writeUniforms(draws.stream().map(Draw::uniforms).toArray(Uniforms[]::new));
        final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        final GpuBuffer indexBuffer = indices.getBuffer(draws.stream().mapToInt(Draw::indexCount).max().orElseThrow());

        // Depth is reversed
        try (final RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Hot air",
                target.getColorTextureView(), Optional.of(new Vector4f()), target.getDepthTextureView(), OptionalDouble.of(0.0))) {
            pass.setPipeline(AeroRenderPipelines.HOT_AIR);
            RenderSystem.bindDefaultUniforms(pass);
            pass.bindTexture("SideSampler", textures.getTexture(SIDE_TEXTURE).getTextureView(), repeat);
            pass.bindTexture("TopSampler", textures.getTexture(TOP_TEXTURE).getTextureView(), repeat);

            for (int i = 0; i < uniforms.length; i++) {
                pass.setUniform("HotAir", uniforms[i]);
                pass.setVertexBuffer(0, draws.get(i).buffer().slice());
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(draws.get(i).indexCount(), 1, 0, 0, 0);
            }
        }
    }

    private static void blend(final RenderTarget main, final RenderTarget hotAir, final RenderTarget scene) {
        final CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        final GpuSampler nearest = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

        encoder.copyTextureToTexture(main.getColorTexture(), scene.getColorTexture(), 0, 0, 0, 0, 0, main.width, main.height);

        try (final RenderPass pass = encoder.createRenderPass(() -> "Hot air blend", main.getColorTextureView(), Optional.empty())) {
            pass.setPipeline(AeroRenderPipelines.HOT_AIR_BLEND);
            RenderSystem.bindDefaultUniforms(pass);
            pass.bindTexture("SceneSampler", scene.getColorTextureView(), nearest);
            pass.bindTexture("SceneDepthSampler", main.getDepthTextureView(), nearest);
            pass.bindTexture("HotAirSampler", hotAir.getColorTextureView(), nearest);
            pass.bindTexture("HotAirDepthSampler", hotAir.getDepthTextureView(), nearest);
            pass.draw(3, 1, 0, 0);
        }
    }

    private static void freeTargets() {
        if (hotAir != null) {
            hotAir.destroyBuffers();
            hotAir = null;
        }

        if (scene != null) {
            scene.destroyBuffers();
            scene = null;
        }
    }
}
