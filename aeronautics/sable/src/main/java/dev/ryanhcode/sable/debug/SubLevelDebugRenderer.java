package dev.ryanhcode.sable.debug;

import dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.LivingEntityStickExtension;
import dev.ryanhcode.sable.network.client.ClientSableInterpolationState;
import dev.ryanhcode.sable.network.client.SubLevelSnapshotInterpolator;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

/**
 * Draws the bounds of sub-levels and of the entities on them, together with the hitboxes of entities.
 */
public class SubLevelDebugRenderer implements DebugRenderer.SimpleDebugRenderer {

    @Override
    public void emitGizmos(final double camX, final double camY, final double camZ, final DebugValueAccess debugValues, final Frustum frustum, final float partialTicks) {
        final Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null || !minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES)) {
            return;
        }

        final SubLevelContainer container = SubLevelContainer.getContainer(minecraft.level);

        if (container != null) {
            for (final SubLevel subLevel : container.getAllSubLevels()) {
                drawSubLevel((ClientSubLevel) subLevel);
            }
        }

        for (final Entity entity : minecraft.level.entitiesForRendering()) {
            if (!entity.isInvisible() && frustum.isVisible(entity.getBoundingBox())) {
                drawEntity(entity, partialTicks);
            }
        }
    }

    private static void drawSubLevel(final ClientSubLevel subLevel) {
        final BoundingBox3dc bounds = subLevel.boundingBox();
        Gizmos.cuboid(new AABB(bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ()), GizmoStyle.stroke(0xB2808080));

        final Pose3dc pose = subLevel.renderPose();
        final BoundingBox3ic plot = subLevel.getPlot().getBoundingBox();
        final Vec3 center = JOMLConversion.toMojang(pose.rotationPoint());
        OrientedBoxGizmo.draw(AABB.ofSize(center, 0.25, 0.25, 0.25), pose::transformPosition, 0xFFB2B280);
        OrientedBoxGizmo.draw(new AABB(plot.minX(), plot.minY(), plot.minZ(), plot.maxX() + 1.0, plot.maxY() + 1.0, plot.maxZ() + 1.0), pose::transformPosition, 0xFFE58080);

        if (ClientSableInterpolationState.RENDER_INTERPOLATION_BOUNDS) {
            final Vector3d size = bounds.size(new Vector3d());

            for (final SubLevelSnapshotInterpolator.Snapshot snapshot : subLevel.getInterpolator().buffer) {
                Gizmos.cuboid(AABB.ofSize(JOMLConversion.toMojang(snapshot.pose().position()), size.x, size.y, size.z), GizmoStyle.stroke(0x8000FFFF));
            }
        }
    }

    private static void drawEntity(final Entity entity, final float partialTicks) {
        if (Sable.HELPER.getTrackingSubLevel(entity) instanceof final ClientSubLevel subLevel) {
            final Quaterniondc customOrientation = EntitySubLevelUtil.getCustomEntityOrientation(entity, partialTicks);
            final Quaterniond orientation = new Quaterniond(customOrientation == null ? JOMLConversion.QUAT_IDENTITY : customOrientation)
                    .rotateY(SubLevelEntityCollision.getHitBoxYaw(subLevel.renderPose()));
            final Vec3 eye = entity.getEyePosition();
            final Vec3 offset = entity.getPosition(partialTicks).subtract(entity.position());

            OrientedBoxGizmo.draw(entity.getBoundingBox(),
                    corner -> JOMLConversion.toMojang(orientation.transform(JOMLConversion.toJOML(corner.subtract(eye)))).add(eye).add(offset), 0x66FFFF00);
        }

        final Vec3 plotPosition = ((EntityStickExtension) entity).sable$getPlotPosition();

        if (plotPosition != null && Sable.HELPER.getContaining(entity.level(), plotPosition) instanceof final ClientSubLevel subLevel) {
            drawEntityBox(entity, subLevel.renderPose().transformPosition(plotPosition), 0x3300FF00);

            if (entity instanceof final LivingEntityStickExtension living) {
                drawEntityBox(entity, subLevel.renderPose().transformPosition(living.sable$getLerpTarget()), 0x33FF00FF);
            }
        }
    }

    private static void drawEntityBox(final Entity entity, final Vec3 position, final int color) {
        Gizmos.cuboid(entity.getDimensions(entity.getPose()).makeBoundingBox(position), GizmoStyle.stroke(color));
    }
}
