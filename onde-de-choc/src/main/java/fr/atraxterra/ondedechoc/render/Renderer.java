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
import fr.atraxterra.ondedechoc.engine.Motes;
import fr.atraxterra.ondedechoc.engine.Reels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.jspecify.annotations.Nullable;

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
        for (int i = 0; i < 13 + Frame.MAX_LIGHTS * 2 + Frame.MAX_SHOCKS * 2; i++) {
            size.putVec4();
        }
        FRAME_SIZE = size.putIVec4().get();
    }

    private static final Vector4fc NOTHING = new Vector4f(0f, 0f, 0f, 0f);

    private static final Frame FRAME = new Frame();
    private static MappableRingBuffer uniforms;
    private static final Batch FILMS = new Batch("films", Reels.FLOATS, Reels.INTS);
    private static final Batch GLOWS = new Batch("halos", Motes.FLOATS, Motes.INTS);
    private static final Batch SPARKS = new Batch("etincelles", Motes.FLOATS, Motes.INTS);
    private static TextureTarget scene;
    private static TextureTarget smoke;
    /** Le decor mesure par la passe DECOR : distance, distance de ce qu'on voit derriere, part effacee. */
    private static TextureTarget decor;
    /** Le relief lointain d'un autre mod, pour l'image en cours. */
    private static @Nullable GpuTextureView farDepth;
    private static @Nullable GpuTextureView farColor;
    private static boolean broken;
    private static boolean checked;

    /** Le temps passe a preparer la derniere image, en nanosecondes ; montre par la commande d'essai. */
    public static long spent;
    public static int drawn;

    private Renderer() {
    }

    /** Faux tant que les films se chargent, ou si la carte graphique refuse nos passes : NTM garde alors ses propres effets. */
    public static boolean works() {
        return checked && !broken && Film.allReady();
    }

    public static boolean broken() {
        return broken;
    }

    /** Compile les passes des l'arrivee dans un monde, pour que la premiere explosion ne fasse pas sauter le jeu. */
    private static void check() {
        checked = true;
        for (RenderPipeline pipeline : Pipelines.ALL) {
            if (!RenderSystem.getDevice().precompilePipeline(pipeline).isValid()) {
                broken = true;
                OndeDeChoc.LOG.error("La carte graphique refuse la passe {} : NTM garde ses effets", pipeline.getLocation());
            }
        }
    }

    public static void draw(RenderLevelStageEvent.AfterLevel event) {
        if (broken) {
            return;
        }
        try {
            if (!checked) {
                check();
            }
            Film.send();
            if (Engine.idle()) {
                release();
                return;
            }
            long start = System.nanoTime();
            render(event.getLevelRenderState(), new Matrix4f(event.getModelViewMatrix()));
            spent = System.nanoTime() - start;
        } catch (RuntimeException error) {
            // un pilote qui refuse une passe ou une image ne doit pas couter la partie au joueur
            broken = true;
            Engine.clear();
            OndeDeChoc.LOG.error("Onde de Choc ne peut pas dessiner sur cette carte graphique : NTM reprend ses effets", error);
        }
    }

    private static void render(LevelRenderState state, Matrix4f view) {
        Minecraft game = Minecraft.getInstance();
        CameraRenderState camera = state.cameraRenderState;
        Vec3 eye = camera.pos;
        float partial = game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float seconds = (Math.floorMod(game.level.getGameTime(), 72_000L) + partial) / 20f;
        // sous un tir d'artillerie, chaque explosion se contente de moins
        FRAME.begin(eye.x, eye.y, eye.z, seconds, Math.clamp(12f / Engine.count(), 0.35f, 1f));
        Vector3f ahead = camera.orientation.transform(new Vector3f(0f, 0f, -1f));
        FRAME.looking(ahead.x, ahead.y, ahead.z);
        Engine.draw(FRAME, partial);
        if (FRAME.empty()) {
            return;
        }

        RenderTarget main = game.gameRenderer.mainRenderTarget();
        // beaucoup de fumee a l'ecran : elle est calculee en plus petit, elle est assez douce pour ca
        prepareTargets(main, Settings.on(Settings.SMALL) || Engine.count() > 6 ? 0.5f : 1f);
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        boolean lights = FRAME.lightCount > 0 && Settings.on(Settings.LIGHT);
        boolean shocks = FRAME.shockCount > 0;
        scene.copyDepthFrom(main);

        FarDepth.Source horizon = FarDepth.source();
        farDepth = horizon == null ? null : horizon.depth();
        farColor = farDepth == null ? null : horizon.color();
        GpuBufferSlice frame = writeFrame(state, camera, view, farDepth == null ? null : horizon);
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

        int films = FRAME.reels.count();
        int glows = FRAME.glows.count();
        int sparks = FRAME.sparks.count();
        drawn = films + glows + sparks;
        if (drawn > 0) {
            try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / decor", decor.getColorTextureView(), Optional.empty())) {
                pass.setPipeline(Pipelines.DECOR);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                pass.setUniform("OndeFrame", frame);
                bindDepths(pass, near);
                pass.draw(3, 1, 0, 0);
            }
        }
        if (films > 0) {
            FILMS.write(FRAME.reels.floats, FRAME.reels.ints, films);
        }
        if (drawn > 0) {
            try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / films", smoke.getColorTextureView(), Optional.of(NOTHING))) {
                if (films > 0) {
                    pass.setPipeline(Pipelines.FILMS);
                    bindMatter(pass, frame, transforms);
                    drawFilms(pass, films);
                    FILMS.rotate();
                }
            }
        }
        if (films + glows > 0) {
            if (glows > 0) {
                motePass(encoder, "halos", smoke.getColorTextureView(), Pipelines.GLOWS, frame, transforms, GLOWS, FRAME.glows);
            }
            copyColor(encoder, main);
            try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / pose", main.getColorTextureView(), Optional.empty())) {
                pass.setPipeline(Pipelines.MERGE);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                pass.setUniform("OndeFrame", frame);
                pass.bindTexture("SceneColor", scene.getColorTextureView(), near);
                pass.bindTexture("Smoke", smoke.getColorTextureView(), soft);
                pass.draw(3, 1, 0, 0);
            }
        }
        if (sparks > 0) {
            motePass(encoder, "etincelles", main.getColorTextureView(), Pipelines.SPARKS, frame, transforms, SPARKS, FRAME.sparks);
        }
        uniforms.rotate();
    }

    /** Les films de la plus lointaine explosion a la plus proche, par suites d'une meme planche. */
    private static void drawFilms(RenderPass pass, int count) {
        // de loin, les reductions evitent que la fumee ne scintille
        GpuSampler soft = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, true);
        for (int from = 0; from < count; ) {
            Film film = FRAME.reels.films[FILMS.index(from)];
            int to = from + 1;
            while (to < count && FRAME.reels.films[FILMS.index(to)] == film) {
                to++;
            }
            pass.bindTexture("Main", film.main(), soft);
            pass.bindTexture("Sides", film.sides(), soft);
            pass.bindTexture("Motion", film.motion(), soft);
            pass.setVertexBuffer(0, FILMS.slice(from, to - from));
            pass.draw(6, to - from, 0, 0);
            from = to;
        }
    }

    private static void motePass(CommandEncoder encoder, String name, GpuTextureView target, RenderPipeline pipeline,
                                 GpuBufferSlice frame, GpuBufferSlice transforms, Batch batch, Motes motes) {
        int count = motes.count();
        batch.write(motes.floats, motes.ints, count);
        try (RenderPass pass = encoder.createRenderPass(() -> "Onde de Choc / " + name, target, Optional.empty())) {
            pass.setPipeline(pipeline);
            bindMatter(pass, frame, transforms);
            if (pipeline == Pipelines.SPARKS) {
                pass.bindTexture("Smoke", smoke.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            }
            pass.setVertexBuffer(0, batch.slice(0, count));
            pass.draw(6, count, 0, 0);
        }
        batch.rotate();
    }

    private static void bindMatter(RenderPass pass, GpuBufferSlice frame, GpuBufferSlice transforms) {
        GpuSampler soft = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("DynamicTransforms", transforms);
        pass.setUniform("OndeFrame", frame);
        pass.bindTexture("Palette", Palette.view(), soft);
        pass.bindTexture("Decor", decor.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
        pass.bindTexture("Lightmap", Minecraft.getInstance().gameRenderer.lightmap(), soft);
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
            bindDepths(pass, depthSampler);
            pass.draw(3, 1, 0, 0);
        }
    }

    private static void bindDepths(RenderPass pass, GpuSampler sampler) {
        pass.bindTexture("SceneDepth", scene.getDepthTextureView(), sampler);
        // sans relief lointain, le shader ne lit pas ces deux-la ; il faut quand meme les fournir
        pass.bindTexture("FarDepth", farDepth == null ? scene.getDepthTextureView() : farDepth, sampler);
        pass.bindTexture("FarColor", farColor == null ? scene.getColorTextureView() : farColor, sampler);
    }

    private static void prepareTargets(RenderTarget main, float share) {
        if (scene == null || scene.width != main.width || scene.height != main.height || scene.useStencil != main.useStencil) {
            if (scene != null) {
                scene.destroyBuffers();
            }
            scene = new TextureTarget("Onde de Choc / image", main.width, main.height, true, main.useStencil, GpuFormat.RGBA8_UNORM);
        }
        if (decor == null || decor.width != main.width || decor.height != main.height) {
            if (decor != null) {
                decor.destroyBuffers();
            }
            decor = new TextureTarget("Onde de Choc / decor", main.width, main.height, false, Pipelines.HDR);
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
        if (decor != null) {
            decor.destroyBuffers();
            decor = null;
        }
        farDepth = null;
        farColor = null;
        if (FarDepth.source() != null) {
            FarDepth.source().forget();
        }
    }

    private static GpuBufferSlice writeFrame(LevelRenderState state, CameraRenderState camera, Matrix4f view, FarDepth.@Nullable Source horizon) {
        if (uniforms == null) {
            uniforms = new MappableRingBuffer(() -> "Onde de Choc / image", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, FRAME_SIZE);
        }
        GpuBuffer buffer = uniforms.currentBuffer();
        Vector3f up = camera.orientation.transform(new Vector3f(0f, 1f, 0f));
        Vector3f forward = camera.orientation.transform(new Vector3f(0f, 0f, -1f));
        Matrix4f projection = camera.projectionMatrix;
        Sky sky = Sky.of(state);
        FogData fog = camera.fogData;
        // sous l'eau, dans la lave, au Nether ou aveugle, on ne voit pas plus loin que le brouillard ;
        // celui de l'air libre, lui, ne doit pas cacher un champignon qui monte a l'horizon
        boolean thick = fog.environmentalEnd < 400f;
        // le bord du monde charge : le jeu le noie dans la brume, le relief lointain le remplace
        float fadeStart = horizon == null ? fog.renderDistanceStart : horizon.fadeStart();
        float fadeEnd = horizon == null ? fog.renderDistanceEnd : horizon.fadeEnd();

        try (GpuBufferSlice.MappedView mapped = buffer.map(false, true)) {
            Std140Builder out = Std140Builder.intoBuffer(mapped.data())
                    .putVec4(sky.dirX, sky.dirY, sky.dirZ, sky.day)
                    .putVec4(sky.sunR, sky.sunG, sky.sunB, 0f)
                    .putVec4(sky.skyR, sky.skyG, sky.skyB, 0f)
                    .putVec4(sky.groundR, sky.groundG, sky.groundB, 0f)
                    .putVec4(fog.color.x, fog.color.y, fog.color.z, 1400f)
                    .putVec4(projection.m22(), projection.m32(), 0f, 0f)
                    .putVec4(smoke.width, smoke.height, 1f / smoke.width, 1f / smoke.height)
                    .putVec4(FRAME.time, 1f, 0f, 1f)
                    .putVec4(horizon == null ? 0f : horizon.a(), horizon == null ? 0f : horizon.b(), horizon == null ? 0f : horizon.empty(), horizon == null ? 0f : farColor == null ? 1f : 2f)
                    .putVec4(fadeStart, Math.max(fadeEnd, fadeStart + 1f), horizon == null ? 0f : 1f, 0f)
                    .putVec4(thick ? fog.environmentalStart : 0f, thick ? fog.environmentalEnd : 0f, 0f, 0f)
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
