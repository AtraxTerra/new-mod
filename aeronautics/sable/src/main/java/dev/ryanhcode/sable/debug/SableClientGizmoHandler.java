package dev.ryanhcode.sable.debug;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Handler for debug client gizmos
 */
public class SableClientGizmoHandler implements DebugRenderer.SimpleDebugRenderer {

    private Vec3 mouseDir = Vec3.ZERO;
    private boolean enabled = false;
    private @Nullable GizmoSelection selection;

    /**
     * Gets the current mouse hover selection
     * @return the current gizmo selection, or null if none is found
     */
    public @Nullable GizmoSelection getSelection() {
        return this.selection;
    }

    @Override
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        final Minecraft minecraft = Minecraft.getInstance();

        if (!this.enabled || minecraft.level == null) {
            return;
        }

        final SubLevelContainer container = SubLevelContainer.getContainer(minecraft.level);
        assert container != null;

        final Vec3 cameraPos = new Vec3(camX, camY, camZ);
        this.updateMouseDir(minecraft);
        this.selection = this.findSelection(container, cameraPos);

        for (final SubLevel subLevel : container.getAllSubLevels()) {
            final Vec3 center = JOMLConversion.toMojang(((ClientSubLevel) subLevel).renderPose().position());
            Gizmos.cuboid(AABB.ofSize(center, 0.2, 0.2, 0.2), GizmoStyle.fill(0x66FFFFFF)).setAlwaysOnTop();

            for (final Direction.Axis axis : Direction.Axis.VALUES) {
                final Vec3 normal = Direction.get(Direction.AxisDirection.POSITIVE, axis).getUnitVec3();
                final boolean selected = this.selection != null && this.selection.subLevel().equals(subLevel.getUniqueId()) && this.selection.axis() == axis;
                final float brightness = selected ? 0.96f : 0.8f;
                final int color = ARGB.colorFromFloat(0.9f,
                        (float) Math.max(normal.x, 0.2) * brightness,
                        (float) Math.max(normal.y, 0.2) * brightness,
                        (float) Math.max(normal.z, 0.2) * brightness);
                Gizmos.cuboid(getArrow(center, normal), GizmoStyle.fill(color)).setAlwaysOnTop();
            }
        }
    }

    private static AABB getArrow(final Vec3 center, final Vec3 normal) {
        return AABB.ofSize(center.add(normal.scale(0.125)), 0.08, 0.08, 0.08).expandTowards(normal.scale(2.0));
    }

    private @Nullable GizmoSelection findSelection(final SubLevelContainer container, final Vec3 cameraPos) {
        for (final SubLevel subLevel : container.getAllSubLevels()) {
            final Vec3 center = JOMLConversion.toMojang(((ClientSubLevel) subLevel).renderPose().position());

            for (final Direction.Axis axis : Direction.Axis.VALUES) {
                final Vec3 normal = Direction.get(Direction.AxisDirection.POSITIVE, axis).getUnitVec3();

                if (getArrow(center, normal).inflate(0.1).clip(cameraPos, cameraPos.add(this.mouseDir.scale(100.0))).isPresent()) {
                    return new GizmoSelection(subLevel.getUniqueId(), axis);
                }
            }
        }

        return null;
    }

    private void updateMouseDir(final Minecraft minecraft) {
        final Camera camera = minecraft.gameRenderer.mainCamera();
        final double width = minecraft.getWindow().getScreenWidth();
        final double height = minecraft.getWindow().getScreenHeight();
        final double x = minecraft.mouseHandler.xpos() / width * 2.0 - 1.0;
        final double y = 1.0 - minecraft.mouseHandler.ypos() / height * 2.0;
        final double tan = Math.tan(Math.toRadians(camera.getFov()) / 2.0);
        final Vector3f direction = camera.rotation().transform(new Vector3f((float) (x * tan * width / height), (float) (y * tan), -1.0f));

        this.mouseDir = new Vec3(direction).normalize();
    }

    public void start() {
        final Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new GizmoScreen());
        this.enabled = true;
    }

    public void stop() {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof GizmoScreen) {
            minecraft.gui.setScreen(null);
        }
        this.enabled = false;
    }

    public Vec3 getMouseDir() {
        return this.mouseDir;
    }
}
