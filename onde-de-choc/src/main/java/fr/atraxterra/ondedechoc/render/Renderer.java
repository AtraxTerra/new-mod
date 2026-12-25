package fr.atraxterra.ondedechoc.render;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import fr.atraxterra.ondedechoc.OndeDeChoc;
import fr.atraxterra.ondedechoc.Settings;
import fr.atraxterra.ondedechoc.engine.Engine;
import fr.atraxterra.ondedechoc.engine.Frame;
import fr.atraxterra.ondedechoc.engine.Puffs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.joml.Vector4fc;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Dessine les explosions une fois le monde pose, avant la main du joueur : la lueur sur le
 * decor, l'onde dans l'air, puis la fumee, calculee a part et posee par-dessus.
 */
public final class Renderer {

    private static final int FRAME_SIZE;

    static {
        Std140SizeCalculator size = new Std140SizeCalculator();
        for (int i = 0; i < 10 + Frame.MAX_LIGHTS * 2 + Frame.MAX_SHOCKS * 2; i++) {
            size.putVec4();
        }
        FRAME_SIZE = size.putIVec4().get();
    }

    private static final Vector4fc NOTHING = new Vector4f(0f, 0f, 0f, 0f);

    private static final Frame FRAME = new Frame();
    private static MappableRingBuffer uniforms;
    private static final Heap PUFFS = new Heap("bouffees");
    private static final Heap SPARKS = new Heap("etincelles");
    private static TextureTarget scene;
    private static TextureTarget smoke;
    private static boolean broken;

    /** Le temps passe a preparer la derniere image, en nanosecondes ; montre par la commande d'essai. */
    public static long spent;
    /** La part de ce temps passee a placer les bouffees. */
    public static long thought;
    public static int drawn;

    private Renderer() {
    }

    public static void draw(RenderLevelStageEvent.AfterLevel event) {
        if (broken || Engine.idle()) {
            if (Engine.idle()) {
                release();
            }
            return;
        }
        try {
            long start = System.nanoTime();
            render(event.getLevelRenderState(), new Matrix4f(event.getModelViewMatrix()));
            spent = System.nanoTime() - start;
        } catch (RuntimeException error) {
            // un pilote qui refuse une passe ne doit pas couter la partie au joueur
            broken = true;
            OndeDeChoc.LOG.error("Onde de Choc ne peut pas dessiner sur cette carte graphique ; effets coupes", error);
        }
    }

    private static void render(LevelRenderState state, Matrix4f view) {
        Minecraft game = Minecraft.getInstance();
        CameraRenderState camera = state.cameraRenderState;
        Vec3 eye = camera.pos;
        float partial = game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Settings.Quality quality = Settings.quality();
        float seconds = (Math.floorMod(game.level.getGameTime(), 72_000L) + partial) / 20f;
        FRAME.begin(eye.x, eye.y, eye.z, seconds, quality.detail);
        long before = System.nanoTime();
        Engine.draw(FRAME, partial);
        thought = System.nanoTime() - before;
        if (FRAME.empty()) {
            return;
        }

        RenderTarget main = game.gameRenderer.mainRenderTarget();
        prepareTargets(main, quality.screen);
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        boolean lights = FRAME.lightCount > 0 && Settings.on(Settings.LIGHT);
        boolean shocks = FRAME.shockCount > 0 && Settings.on(Settings.AIR);
        scene.copyDepthFrom(main);

        GpuBufferSlice frame = writeFrame(state, camera, view);
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(view);
        GpuSampler near = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        GpuSampler soft = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);

        if (lights) {
            copyColor(encoder, main);
            screenPass("lueur", main.getColorTextureView(), Pipelines.LIGHT, frame, transforms, "SceneColor", near, near);
        }
        if (shocks) {
            copyColor(encoder, main);
            screenPass("onde", main.getColorTextureView(), Pipelines.SHOCK, frame, transforms, "SceneColor", soft, near);
        }

        int count = FRAME.puffs.count();
        int fine = FRAME.sparks.count();
        drawn = count + fine;
        if (count > 0) {
            puffPass(encoder, "fumee", smoke.getColorTextureView(), Optional.of(NOTHING), Pipelines.PUFFS, frame, transforms, PUFFS, FRAME.puffs);
            try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / pose", main.getColorTextureView(), Optional.empty())) {
                pass.setPipeline(Pipelines.MERGE);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                pass.setUniform("OndeFrame", frame);
                pass.bindTexture("Smoke", smoke.getColorTextureView(), soft);
                pass.draw(3, 1, 0, 0);
            }
        }
        if (fine > 0) {
            puffPass(encoder, "etincelles", main.getColorTextureView(), Optional.empty(), Pipelines.SPARKS, frame, transforms, SPARKS, FRAME.sparks);
        }
        uniforms.rotate();
    }

    private static void puffPass(CommandEncoder encoder, String name, GpuTextureView target, Optional<Vector4fc> clear, RenderPipeline pipeline,
                                 GpuBufferSlice frame, GpuBufferSlice transforms, Heap heap, Puffs puffs) {
        GpuSampler near = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        GpuSampler soft = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        GpuBufferSlice buffer = heap.write(puffs);
        try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / " + name, target, clear)) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setUniform("OndeFrame", frame);
            pass.bindTexture("Noise", Textures.noise(), RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, true));
            pass.bindTexture("Palette", Textures.palette(), soft);
            pass.bindTexture("SceneDepth", scene.getDepthTextureView(), near);
            pass.bindTexture("Lightmap", Minecraft.getInstance().gameRenderer.lightmap(), soft);
            pass.setVertexBuffer(0, buffer);
            pass.draw(6, puffs.count(), 0, 0);
        }
        heap.rotate();
    }

    private static void copyColor(CommandEncoder encoder, RenderTarget main) {
        encoder.copyTextureToTexture(main.getColorTexture(), scene.getColorTexture(), 0, 0, 0, 0, 0, main.width, main.height);
    }

    private static void screenPass(String name, GpuTextureView target, RenderPipeline pipeline, GpuBufferSlice frame,
                                   GpuBufferSlice transforms, String color, GpuSampler colorSampler, GpuSampler depthSampler) {
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Onde de Choc / " + name, target, Optional.empty())) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setUniform("OndeFrame", frame);
            pass.bindTexture(color, scene.getColorTextureView(), colorSampler);
            pass.bindTexture("SceneDepth", scene.getDepthTextureView(), depthSampler);
            pass.draw(3, 1, 0, 0);
        }
    }

    private static void prepareTargets(RenderTarget main, float share) {
        if (scene == null || scene.width != main.width || scene.height != main.height || scene.useStencil != main.useStencil) {
            if (scene != null) {
                scene.destroyBuffers();
            }
            scene = new TextureTarget("Onde de Choc / decor", main.width, main.height, true, main.useStencil, GpuFormat.RGBA8_UNORM);
        }
        int width = Math.max(1, Math.round(main.width * share));
        int height = Math.max(1, Math.round(main.height * share));
        if (smoke == null || smoke.width != width || smoke.height != height) {
            if (smoke != null) {
                smoke.destroyBuffers();
            }
            smoke = new TextureTarget("Onde de Choc / fumee", width, height, false, Pipelines.HDR);
        }
    }

    /** Rend la memoire de la carte quand plus rien n'explose. */
    private static void release() {
        if (scene != null) {
            scene.destroyBuffers();
            scene = null;
        }
        if (smoke != null) {
            smoke.destroyBuffers();
            smoke = null;
        }
    }

    private static GpuBufferSlice writeFrame(LevelRenderState state, CameraRenderState camera, Matrix4f view) {
        if (uniforms == null) {
            uniforms = new MappableRingBuffer(() -> "Onde de Choc / image", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, FRAME_SIZE);
        }
        GpuBuffer buffer = uniforms.currentBuffer();
        Vector3f up = camera.orientation.transform(new Vector3f(0f, 1f, 0f));
        Vector3f forward = camera.orientation.transform(new Vector3f(0f, 0f, -1f));
        Matrix4f projection = camera.projectionMatrix;
        Sky sky = Sky.of(state);
        boolean open = camera.fogType == FogType.NONE || camera.fogType == FogType.ATMOSPHERIC;
        float reach = open ? 1400f : Math.max(4f, camera.fogData.environmentalEnd * 0.45f);
        Vector4f fog = camera.fogData.color;

        try (GpuBufferSlice.MappedView mapped = buffer.map(false, true)) {
            Std140Builder out = Std140Builder.intoBuffer(mapped.data())
                    .putVec4(sky.dirX, sky.dirY, sky.dirZ, sky.day)
                    .putVec4(sky.sunR, sky.sunG, sky.sunB, 0f)
                    .putVec4(sky.skyR, sky.skyG, sky.skyB, 0f)
                    .putVec4(sky.groundR, sky.groundG, sky.groundB, 0f)
                    .putVec4(fog.x, fog.y, fog.z, reach)
                    .putVec4(projection.m22(), projection.m32(), camera.depthFar, open ? 0.62f : 1f)
                    .putVec4(smoke.width, smoke.height, 1f / smoke.width, 1f / smoke.height)
                    .putVec4(FRAME.time, 1f, 0f, 1f)
                    .putVec4(up.x, up.y, up.z, 0f)
                    .putVec4(forward.x, forward.y, forward.z, 0f);
            putAll(out, FRAME.lights);
            putAll(out, FRAME.shocks);
            out.putIVec4(FRAME.lightCount, FRAME.shockCount, 0, 0);
        }
        return buffer.slice();
    }

    private static void putAll(Std140Builder out, float[] values) {
        for (int i = 0; i < values.length; i += 4) {
            out.putVec4(values[i], values[i + 1], values[i + 2], values[i + 3]);
        }
    }
}
