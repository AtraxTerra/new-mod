package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Where a point of the item held in first person appears in the world. The hand is drawn with its own field of view, so
 * that what starts at the item has to be drawn from a slightly different place than the item itself.
 */
public class HeldItemFocus {

    /**
     * Relative to the camera, with the axes of the world
     */
    private final Vector3f position = new Vector3f();

    /**
     * Remembers the origin of the given pose, while the hand is drawn
     */
    public void capture(final PoseStack ms) {
        ms.last().pose().transformPosition(this.position.zero());
    }

    public Vec3 relativeToCamera() {
        final Minecraft minecraft = Minecraft.getInstance();
        final Camera camera = minecraft.gameRenderer.mainCamera();
        final float fov = camera.getFov();
        final float handFov = minecraft.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.hudFov;

        final Vector3f view = camera.rotation().transformInverse(new Vector3f(this.position));
        if (handFov > 0.0F) {
            final float widening = (float) (Math.tan(fov / 2.0F * Mth.DEG_TO_RAD) / Math.tan(handFov / 2.0F * Mth.DEG_TO_RAD));
            view.mul(widening, widening, 1.0F);
        }

        camera.rotation().transform(view).mul(100.0F / fov);
        return new Vec3(view);
    }
}
