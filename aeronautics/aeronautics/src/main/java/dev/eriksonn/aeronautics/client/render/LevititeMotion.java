package dev.eriksonn.aeronautics.client.render;

import dev.eriksonn.aeronautics.index.AeroBlocks;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.physics.config.block_properties.PhysicsBlockPropertyHelper;
import dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData;
import dev.ryanhcode.sable.physics.floating_block.FloatingBlockMaterial;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.util.SableMathUtils;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The smoothed motion of a sub-level, which the levitite in it reacts to
 */
public final class LevititeMotion {

    private static final double SMOOTHING_SPEED = 0.5;
    private static final double MIN_SPEED_SQUARED = 1.0e-6;
    private static final int TICKS_PER_SECOND = 20;

    private static final Map<ClientSubLevel, LevititeMotion> MOTIONS = new WeakHashMap<>();

    private final Vector3d linearVelocity = new Vector3d();
    private final Vector3d lastLinearVelocity = new Vector3d();
    private final Vector3d angularVelocity = new Vector3d();
    private final Vector3d lastAngularVelocity = new Vector3d();
    private final Vector3d gravity = new Vector3d();

    /**
     * What the shader gets, in the space of the sub-level. Velocities are per second.
     */
    record Frame(boolean subLevel, Vector3fc linearVelocity, Vector3fc angularVelocity, Matrix4f slowFriction, Matrix4f fastFriction, float transitionSpeed, float gravityStrength) {
    }

    private LevititeMotion() {
    }

    static LevititeMotion of(final ClientSubLevel subLevel) {
        return MOTIONS.computeIfAbsent(subLevel, key -> new LevititeMotion());
    }

    public static void tick() {
        MOTIONS.keySet().removeIf(ClientSubLevel::isRemoved);
        MOTIONS.forEach((subLevel, motion) -> motion.tick(subLevel));
    }

    private void tick(final ClientSubLevel subLevel) {
        final Pose3dc pose = subLevel.logicalPose();
        final Pose3dc lastPose = subLevel.lastPose();

        this.lastLinearVelocity.set(this.linearVelocity);
        this.lastAngularVelocity.set(this.angularVelocity);

        // The rotation point moves with the center of mass, which is no motion of the blocks
        final Vector3d linear = pose.position().sub(lastPose.position(), new Vector3d());
        linear.sub(pose.orientation().transform(pose.rotationPoint().sub(lastPose.rotationPoint(), new Vector3d())));

        final Vector3d angular = new Vector3d();
        SableMathUtils.getAngularVelocity(lastPose.orientation(), pose.orientation(), angular);
        pose.orientation().transform(angular);

        this.linearVelocity.lerp(linear, SMOOTHING_SPEED);
        this.angularVelocity.lerp(angular, SMOOTHING_SPEED);
        DimensionPhysicsData.getGravity(subLevel.getLevel(), pose.position(), this.gravity);
    }

    boolean hasGhosts() {
        return (this.linearVelocity.lengthSquared() > MIN_SPEED_SQUARED || this.angularVelocity.lengthSquared() > MIN_SPEED_SQUARED)
                && this.gravity.lengthSquared() > 0.001;
    }

    static Frame still() {
        return frame(false, new Vector3d(), new Vector3d(), new Vector3d());
    }

    Frame frame(final Pose3dc pose, final float partialTick) {
        final Quaterniond toLocal = new Quaterniond(pose.orientation()).conjugate();

        return frame(true,
                toLocal.transform(this.lastLinearVelocity.lerp(this.linearVelocity, partialTick, new Vector3d())).mul(TICKS_PER_SECOND),
                toLocal.transform(this.lastAngularVelocity.lerp(this.angularVelocity, partialTick, new Vector3d())).mul(TICKS_PER_SECOND),
                toLocal.transform(new Vector3d(this.gravity)));
    }

    private static Frame frame(final boolean subLevel, final Vector3d linearVelocity, final Vector3d angularVelocity, final Vector3d gravity) {
        final FloatingBlockMaterial material = PhysicsBlockPropertyHelper.getFloatingMaterial(AeroBlocks.LEVITITE.getDefaultState());
        final Vector3f direction = new Vector3f(gravity);
        final Matrix4f slow = new Matrix4f();
        final Matrix4f fast = new Matrix4f();
        float transitionSpeed = 1.0f;

        if (material != null) {
            friction(direction, (float) material.slowVerticalFriction(), (float) material.slowHorizontalFriction(), slow);
            friction(direction, (float) material.fastVerticalFriction(), (float) material.fastHorizontalFriction(), fast);
            transitionSpeed = (float) material.transitionSpeed();
        }

        return new Frame(subLevel, new Vector3f(linearVelocity), new Vector3f(angularVelocity), slow, fast, transitionSpeed, (float) gravity.length());
    }

    /**
     * @param gravity which way is vertical
     */
    private static void friction(final Vector3f gravity, final float vertical, final float horizontal, final Matrix4f target) {
        final float scale = gravity.lengthSquared() > 1.0e-5f ? (horizontal - vertical) / gravity.lengthSquared() : 0.0f;

        target.zero();
        for (int column = 0; column < 3; column++) {
            for (int row = 0; row < 3; row++) {
                target.set(column, row, gravity.get(column) * gravity.get(row) * scale - (row == column ? horizontal : 0.0f));
            }
        }
        target.m33(1.0f);
    }
}
