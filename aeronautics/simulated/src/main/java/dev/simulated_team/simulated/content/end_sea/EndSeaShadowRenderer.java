package dev.simulated_team.simulated.content.end_sea;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.void_anchor.VoidAnchorBlockEntity;
import dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Draws how deep the sub-levels are in the end sea, seen from below
 */
public class EndSeaShadowRenderer {
    public static final float SHADOW_VOLUME_RADIUS = 256f / 2f;
    private static final int RESOLUTION = 1024;
    private static final int SPREAD_PASSES = 10;

    public static final RenderPipeline SPREAD_PIPELINE = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
            .withLocation(Simulated.path("pipeline/spread_end_sea"))
            .withVertexShader("core/screenquad")
            .withFragmentShader(Simulated.path("core/spread_end_sea"))
            .withBindGroupLayout(BindGroupLayout.builder().withSampler("StrengthSampler").withSampler("DepthSampler").build())
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
            .build();

    private static final Identifier CRACKS = Simulated.path("textures/effects/cracks.png");
    private static final Vector3d SHADOW_CAMERA_POSITION = new Vector3d();
    private static final ObjectArrayList<Vector3dc> voidAnchors = new ObjectArrayList<>();

    private static @Nullable RenderTarget shadows;
    private static @Nullable RenderTarget swap;

    public static void renderShadowMap(final Vec3 camera) {
        final ClientLevel level = Minecraft.getInstance().level;
        final EndSeaPhysics physics = EndSeaPhysicsData.of(level);

        if (physics == null) {
            free();
            return;
        }

        if (shadows == null) {
            shadows = new TextureTarget("End sea shadows", RESOLUTION, RESOLUTION, true, GpuFormat.RGBA8_UNORM);
            swap = new TextureTarget("End sea shadows swap", RESOLUTION, RESOLUTION, true, GpuFormat.RGBA8_UNORM);
        }

        final float radius = SHADOW_VOLUME_RADIUS;
        SHADOW_CAMERA_POSITION.set(Math.floor(camera.x), physics.startY() - radius, Math.floor(camera.z));

        final Matrix4f projection = new Matrix4f().ortho(-radius, radius, -radius, radius, 0.5f, radius);
        final List<ClientSubLevel> subLevels = new ObjectArrayList<>();
        final BoundingBox3d bounds = new BoundingBox3d(
                SHADOW_CAMERA_POSITION.x - radius, SHADOW_CAMERA_POSITION.y, SHADOW_CAMERA_POSITION.z - radius,
                SHADOW_CAMERA_POSITION.x + radius, physics.startY(), SHADOW_CAMERA_POSITION.z + radius);

        for (final SubLevel subLevel : Sable.HELPER.getAllIntersecting(level, bounds)) {
            subLevels.add((ClientSubLevel) subLevel);
        }

        // Look up
        final Quaternionf viewRotation = new Quaternionf().rotateX(Mth.DEG_TO_RAD * -90);
        SimpleSubLevelGroupRenderer.renderGroup(level, subLevels, shadows, projection, JOMLConversion.toMojang(SHADOW_CAMERA_POSITION), viewRotation,
                Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false), false);

        if (!subLevels.isEmpty()) {
            for (int i = 0; i < SPREAD_PASSES / 2; i++) {
                spread(shadows, swap);
                spread(swap, shadows);
            }
        }
    }

    /**
     * Grows what is in the shadow map by a pixel, weaker
     */
    private static void spread(final RenderTarget from, final RenderTarget to) {
        final GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

        try (final RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Spread end sea shadows", to.getColorTextureView(), Optional.empty(), to.getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(SPREAD_PIPELINE);
            RenderSystem.bindDefaultUniforms(pass);
            pass.bindTexture("StrengthSampler", from.getColorTextureView(), sampler);
            pass.bindTexture("DepthSampler", from.getDepthTextureView(), sampler);
            pass.draw(3, 1, 0, 0);
        }
    }

    /**
     * Draws a quad with cracks around each anchor that was rendered
     *
     * @param ms moved so that the camera is at the origin
     */
    public static void submitVoidAnchors(final PoseStack ms, final SubmitNodeCollector collector, final Vec3 camera) {
        for (final Vector3dc voidAnchor : voidAnchors) {
            final float size = 60;

            ms.pushPose();
            ms.translate(voidAnchor.x() - camera.x, voidAnchor.y() - camera.y, voidAnchor.z() - camera.z);
            collector.submitCustomGeometry(ms, RenderTypes.entityTranslucentEmissive(CRACKS), (pose, builder) -> {
                crackVertex(builder, pose, -size, -size, 0.0f, 0.0f);
                crackVertex(builder, pose, size, -size, 1.0f, 0.0f);
                crackVertex(builder, pose, size, size, 1.0f, 1.0f);
                crackVertex(builder, pose, -size, size, 0.0f, 1.0f);
            });
            ms.popPose();
        }

        voidAnchors.clear();
    }

    private static void crackVertex(final VertexConsumer builder, final PoseStack.Pose pose, final float x, final float z, final float u, final float v) {
        builder.addVertex(pose, x, 0.0f, z).setColor(0.5f, 0.0f, 0.0f, 1.0f).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    private static void free() {
        if (shadows != null) {
            shadows.destroyBuffers();
            swap.destroyBuffers();
            shadows = null;
            swap = null;
        }
    }

    /**
     * The depth is 1 at the bottom of the volume and 0 where nothing is, the alpha of the color is the strength of the effect.
     */
    public static @Nullable RenderTarget getShadows() {
        return shadows;
    }

    public static Vector3dc getLastRenderOrigin() {
        return SHADOW_CAMERA_POSITION;
    }

    public static void addVoidAnchor(final VoidAnchorBlockEntity voidAnchor) {
        voidAnchors.add(Sable.HELPER.projectOutOfSubLevel(voidAnchor.getLevel(), JOMLConversion.atCenterOf(voidAnchor.getBlockPos())));
    }
}
