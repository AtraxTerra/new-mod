package dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner;

import dev.simulated_team.simulated.client.render.SimSheets;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import dev.simulated_team.simulated.client.render.SmartBlockEntityRenderer;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.index.AeroPartialModels;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.simulated_team.simulated.util.SimColors;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.ponder.api.level.PonderLevel;
import net.minecraft.client.Minecraft;
import dev.simulated_team.simulated.client.render.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import dev.eriksonn.aeronautics.client.render.AeroRenderPipelines;
import net.minecraft.world.phys.Vec3;

public class HotAirBurnerRenderer extends SmartBlockEntityRenderer<HotAirBurnerBlockEntity> {
    private static final float FLAME_SIZE = 2.0f;
    /**
     * How often the animation repeats
     */
    private static final double FLAME_SPEED = 0.3;

    public HotAirBurnerRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final HotAirBurnerBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        final float signalStrength = Math.max(0, be.getSignalStrength() / 15F);
        final SuperByteBuffer indicator = CachedBuffers.partial(AeroPartialModels.HOT_AIR_BURNER_INDICATOR, be.getBlockState());
        final VertexConsumer vb = buffer.getBuffer(SimSheets.cutout());
        indicator.light(light)
                .color(SimColors.redstone(signalStrength))
                .renderInto(ms.last(), vb);

        if (signalStrength <= 0.0) {
            return;
        }

        ms.pushPose();
        ms.translate(-0.5, 0.35, 0.5);

        final BlockPos pos = be.getBlockPos();
        final Vec3 center = Vec3.atCenterOf(pos);

        final Minecraft minecraft = Minecraft.getInstance();
        Vec3 camera = minecraft.gameRenderer.mainCamera().position();

        if (be.getLevel() instanceof PonderLevel) {
            camera = minecraft.getCameraEntity().getPosition(partialTicks);
        }

        final SubLevel sublevel = Sable.HELPER.getContaining(be);
        if (sublevel != null) {
            camera = sublevel.logicalPose().transformPositionInverse(camera);
        }

        final float angle = (float) Math.atan2(camera.z() - center.z(), camera.x() - center.x());

        final HotAirBurnerBlock.Variant variant = be.getBlockState().getValue(HotAirBurnerBlock.VARIANT);
        final float palette = variant == HotAirBurnerBlock.Variant.FIRE ? 0.25f : 0.75f;

        final double flameTime = Mth.lerp(partialTicks, be.lastRenderTime, be.renderTime) + be.getTimeOffset();

        ms.rotateAround(Axis.YP.rotation((float) (-angle + Math.PI * 0.5f)), 1.0f, 0.0f, 0.0f);
        renderFlame(ms.last(), buffer.getBuffer(AeroRenderPipelines.burnerFlame()), flameTime, be.getFlameIntensity(partialTicks), palette);
        ms.popPose();

        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
    }

    private static void renderFlame(final PoseStack.Pose pose, final VertexConsumer consumer, final double time, final float intensity, final float palette) {
        final int color = ARGB.colorFromFloat(1.0f, Mth.clamp(intensity, 0.0f, 1.0f), palette, 0.0f);
        final int progress = (int) (Mth.positiveModulo(time * FLAME_SPEED, 1.0) * 32000.0);

        for (int corner = 0; corner < 4; corner++) {
            final int right = corner == 1 || corner == 2 ? 1 : 0;
            final int top = corner >= 2 ? 1 : 0;

            consumer.addVertex(pose, right * FLAME_SIZE, top * FLAME_SIZE, 0.0f)
                    .setColor(color)
                    .setUv(right, 1 - top)
                    .setUv2(progress, 0);
        }
    }
}
