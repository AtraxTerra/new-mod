package dev.simulated_team.simulated.ponder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;

/**
 * Draws the shadow of a ponder base plate with a reduced opacity. The opacity is only known when the shadow is submitted,
 * its color is written later, when the submitted geometry is built.
 */
public record ShadowFade(SubmitNodeCollector.CustomGeometryRenderer shadow, float alpha) implements SubmitNodeCollector.CustomGeometryRenderer {

    private static float currentAlpha = 1;

    @Override
    public void render(final PoseStack.Pose pose, final VertexConsumer buffer) {
        currentAlpha = this.alpha;
        try {
            this.shadow.render(pose, buffer);
        } finally {
            currentAlpha = 1;
        }
    }

    public static int apply(final int color) {
        return (int) ((color >>> 24) * currentAlpha) << 24 | color & 0x00_FFFFFF;
    }
}
