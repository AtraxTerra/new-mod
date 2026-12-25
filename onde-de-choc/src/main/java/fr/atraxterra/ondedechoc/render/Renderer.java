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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.OptionalDouble;

/** Dessine les explosions une fois le monde pose, avant la main du joueur. */
public final class Renderer {

    private static final Identifier SHAPES = OndeDeChoc.id("textures/effect/puffs.png");
    private static final Identifier PALETTE = OndeDeChoc.id("textures/effect/palette.png");
    private static final int FRAME_SIZE;

    static {
        Std140SizeCalculator size = new Std140SizeCalculator();
        for (int i = 0; i < 9 + Frame.MAX_LIGHTS * 2; i++) {
            size.putVec4();
        }
        FRAME_SIZE = size.putIVec4().get();
    }

    private static final Frame FRAME = new Frame();
    private static final Sky SKY = new Sky();
    private static final Heap SPRITES = new Heap();
    private static MappableRingBuffer uniforms;
    /** Une copie de l'image, et la profondeur du decor que les sprites partagent. */
    private static TextureTarget scene;
    /** Le relief lointain d'un autre mod, pour l'image en cours. */
    private static @Nullable GpuTextureView farDepth;
    private static @Nullable GpuTextureView farColor;
    private static boolean broken;
    private static boolean checked;

    /** Le temps passe a preparer la derniere image, en nanosecondes, et ce qu'elle contenait ; montres par la commande d'essai. */
    public static long spent;
    public static int drawn;

    private Renderer() {
    }

    /** Faux si la carte graphique refuse nos passes : NTM reprend alors ses propres effets. */
    public static boolean works() {
        if (!checked && RenderSystem.isOnRenderThread()) {
            checked = true;
            for (RenderPipeline pipeline : Pipelines.ALL) {
                if (!RenderSystem.getDevice().precompilePipeline(pipeline).isValid()) {
                    broken = true;
                    OndeDeChoc.LOG.error("La carte graphique refuse la passe {} : NTM garde ses effets", pipeline.getLocation());
                }
            }
        }
        return !broken;
    }

    public static void draw(RenderLevelStageEvent.AfterLevel event) {
        if (broken || Engine.idle()) {
            release();
            return;
        }
        try {
            long start = System.nanoTime();
            render(event.getLevelRenderState(), new Matrix4f(event.getModelViewMatrix()));
            spent = System.nanoTime() - start;
        } catch (RuntimeException error) {
            // un pilote qui refuse une passe ne doit pas couter la partie au joueur
            broken = true;
            Engine.clear();
            OndeDeChoc.LOG.error("Onde de Choc ne peut pas dessiner sur cette carte graphique : NTM reprend ses effets", error);
        }
    }

    private static void render(LevelRenderState state, Matrix4f view) {
        Minecraft game = Minecraft.getInstance();
        CameraRenderState camera = state.cameraRenderState;
        RenderTarget main = game.gameRenderer.mainRenderTarget();
        Vector3f ahead = camera.orientation.transform(new Vector3f(0f, 0f, -1f));
        Vec3 eye = camera.pos;
        // sous un tir d'artillerie, chaque explosion se contente de moins
        FRAME.begin(eye.x, eye.y, eye.z, 2f / (camera.projectionMatrix.m11() * main.height), Math.clamp(16f / Engine.count(), 0.4f, 1f));
        FRAME.looking(ahead.x, ahead.y, ahead.z);
        SKY.read(state.skyRenderState, ahead);
        Engine.draw(FRAME, game.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        drawn = FRAME.sprites().count();
        if (FRAME.empty()) {
            return;
        }

        if (scene == null || scene.width != main.width || scene.height != main.height) {
            release();
            scene = new TextureTarget("Onde de Choc", main.width, main.height, true, false, GpuFormat.RGBA8_UNORM);
        }
        FarDepth.Source horizon = FarDepth.source();
        farDepth = horizon == null ? null : horizon.depth();
        farColor = farDepth == null ? null : horizon.color();
        GpuBufferSlice frame = writeFrame(camera, ahead, farDepth == null ? null : horizon);
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(view);
        GpuSampler near = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        GpuSampler soft = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();

        if (FRAME.lightCount > 0 && Settings.on(Settings.LIGHT)) {
            encoder.copyTextureToTexture(main.getColorTexture(), scene.getColorTexture(), 0, 0, 0, 0, 0, main.width, main.height);
            try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / lueur", main.getColorTextureView(), Optional.empty())) {
                begin(pass, Pipelines.LIGHT, frame, transforms);
                pass.bindTexture("SceneColor", scene.getColorTextureView(), near);
                bindDepths(pass, main, near);
                pass.draw(3, 1, 0, 0);
            }
        }
        if (drawn > 0) {
            try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / decor", scene.getColorTextureView(), Optional.empty(),
                    scene.getDepthTextureView(), OptionalDouble.empty())) {
                begin(pass, Pipelines.DECOR, frame, transforms);
                bindDepths(pass, main, near);
                pass.draw(3, 1, 0, 0);
            }
            GpuBufferSlice buffer = SPRITES.write(FRAME.sprites());
            try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / sprites", main.getColorTextureView(), Optional.empty(),
                    scene.getDepthTextureView(), OptionalDouble.empty())) {
                begin(pass, Pipelines.SPRITES, frame, transforms);
                pass.bindTexture("Shapes", game.getTextureManager().getTexture(SHAPES).getTextureView(), soft);
                pass.bindTexture("Palette", game.getTextureManager().getTexture(PALETTE).getTextureView(), near);
                pass.bindTexture("Lightmap", game.gameRenderer.lightmap(), soft);
                pass.setVertexBuffer(0, buffer);
                pass.draw(6, drawn, 0, 0);
            }
            SPRITES.rotate();
        }
        uniforms.rotate();
    }

    private static void begin(RenderPass pass, RenderPipeline pipeline, GpuBufferSlice frame, GpuBufferSlice transforms) {
        pass.setPipeline(pipeline);
        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("DynamicTransforms", transforms);
        pass.setUniform("OndeFrame", frame);
    }

    private static void bindDepths(RenderPass pass, RenderTarget main, GpuSampler sampler) {
        pass.bindTexture("SceneDepth", main.getDepthTextureView(), sampler);
        // sans relief lointain, le shader ne lit pas ces deux-la ; il faut quand meme les fournir
        pass.bindTexture("FarDepth", farDepth == null ? main.getDepthTextureView() : farDepth, sampler);
        pass.bindTexture("FarColor", farColor == null ? main.getDepthTextureView() : farColor, sampler);
    }

    /** Rend la memoire de la carte quand plus rien n'explose. */
    private static void release() {
        if (scene != null) {
            scene.destroyBuffers();
            scene = null;
            farDepth = null;
            farColor = null;
            if (FarDepth.source() != null) {
                FarDepth.source().forget();
            }
        }
    }

    private static GpuBufferSlice writeFrame(CameraRenderState camera, Vector3f ahead, FarDepth.@Nullable Source horizon) {
        if (uniforms == null) {
            uniforms = new MappableRingBuffer(() -> "Onde de Choc / image", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, FRAME_SIZE);
        }
        GpuBuffer buffer = uniforms.currentBuffer();
        Vector3f up = camera.orientation.transform(new Vector3f(0f, 1f, 0f));
        Matrix4f projection = camera.projectionMatrix;
        FogData fog = camera.fogData;
        // sous l'eau, dans la lave, au Nether ou aveugle, on ne voit pas plus loin que le brouillard ;
        // celui de l'air libre, lui, ne doit pas cacher un champignon qui monte a l'horizon
        boolean thick = fog.environmentalEnd < 400f;
        // le bord du monde charge : le jeu le noie dans la brume, le relief lointain le remplace
        float fadeStart = horizon == null ? fog.renderDistanceStart : horizon.fadeStart();
        float fadeEnd = horizon == null ? fog.renderDistanceEnd : horizon.fadeEnd();

        try (GpuBufferSlice.MappedView mapped = buffer.map(false, true)) {
            Std140Builder out = Std140Builder.intoBuffer(mapped.data())
                    .putVec4(SKY.toward.x, SKY.toward.y, SKY.toward.z, SKY.day)
                    .putVec4(fog.color.x, fog.color.y, fog.color.z, 1400f)
                    .putVec4(projection.m22(), projection.m32(), 0f, 0f)
                    .putVec4(horizon == null ? 0f : horizon.a(), horizon == null ? 0f : horizon.b(), horizon == null ? 0f : horizon.empty(), horizon == null ? 0f : farColor == null ? 1f : 2f)
                    .putVec4(fadeStart, Math.max(fadeEnd, fadeStart + 1f), horizon == null ? 0f : 1f, 0f)
                    .putVec4(thick ? fog.environmentalStart : 0f, thick ? fog.environmentalEnd : 0f, 0f, 0f)
                    .putVec4(up.x, up.y, up.z, 0f)
                    .putVec4(ahead.x, ahead.y, ahead.z, 0f)
                    .putVec4((float) Mth.frac(FRAME.camX), (float) Mth.frac(FRAME.camY), (float) Mth.frac(FRAME.camZ), 0f);
            for (int i = 0; i < FRAME.lights.length; i += 4) {
                out.putVec4(FRAME.lights[i], FRAME.lights[i + 1], FRAME.lights[i + 2], FRAME.lights[i + 3]);
            }
            out.putIVec4(FRAME.lightCount, 0, 0, 0);
        }
        return buffer.slice();
    }
}
