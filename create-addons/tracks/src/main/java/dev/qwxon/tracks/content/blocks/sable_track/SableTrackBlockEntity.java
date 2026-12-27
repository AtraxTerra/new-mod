package dev.qwxon.tracks.content.blocks.sable_track;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.schematics.requirement.ItemRequirement;
import dev.qwxon.tracks.config.TracksServerConfig;
import dev.qwxon.tracks.content.items.SuspensionKeyItem;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.math.OrientedBoundingBox3d;
import dev.ryanhcode.sable.api.physics.force.ForceTotal;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.ClipContextExtension;
import dev.ryanhcode.sable.physics.config.block_properties.PhysicsBlockPropertyHelper;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.Containers;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * One wheel of a track. Mounts side by side with the same facing work together: they share the rotation of their drive
 * wheels, their settings and their colour.
 */
public class SableTrackBlockEntity extends KineticBlockEntity implements BlockEntitySubLevelActor, Clearable {
    public static final int MIN_STRENGTH = 5;
    public static final int MAX_STRENGTH = 180;
    public static final int DEFAULT_STRENGTH = 16;
    public static final int SCAN_RANGE = 16;

    private static final double OFFSET_STEP = 0.125;
    private static final double MAX_SIDE_OFFSET = 1.0;
    private static final double MAX_HEIGHT_OFFSET = 0.75;

    private static final double DEFAULT_SPRING = 0.5;
    private static final double DEFAULT_DAMPING = 0.1;
    private static final double DEFAULT_BUMP_CLEARANCE = 0.5;
    private static final double DEFAULT_BUMP_FORCE = 0.5;
    private static final double DEFAULT_MAX_IMPULSE = 0.5;

    private static final double SUSPENSION_REST_DISTANCE = 0.65;
    private static final double MIN_EXTENSION = -0.45;
    private static final double NO_GROUND = 5.0;

    private static final Collection<SableTrackBlockEntity> QUEUED_TRACKS = new ObjectOpenHashSet<>();

    private final ForceTotal forceTotal = new ForceTotal();
    private final Vector3d queuedForcePos = new Vector3d();
    private final Vector3d queuedForce = new Vector3d();

    /** set by the super constructor */
    private TrackStrengthBehaviour strength;

    private double extension = SUSPENSION_REST_DISTANCE;
    private double lastExtension = this.extension;
    private double lateralOffset;
    private double lastLateralOffset;
    private double longitudinalOffset;
    private double lastLongitudinalOffset;
    private double heightOffset;
    private double lastHeightOffset;

    private double angle;
    private double lastAngle;
    private double angularVelocity;
    private double touchingFriction = 1.0;
    private boolean liftedUp;

    private double springMultiplier = DEFAULT_SPRING;
    private double dampingMultiplier = DEFAULT_DAMPING;
    private double bumpClearanceMultiplier = DEFAULT_BUMP_CLEARANCE;
    private double bumpForceMultiplier = DEFAULT_BUMP_FORCE;
    private double maxImpulseMultiplier = DEFAULT_MAX_IMPULSE;
    private double driveMultiplier = 1.0;
    private double gripMultiplier = 1.0;

    private boolean visualSuspensionHidden;
    private @Nullable DyeColor beltColor;
    private ItemStack heldItem = ItemStack.EMPTY;

    public SableTrackBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(this.strength = new TrackStrengthBehaviour(this));
        this.strength.between(MIN_STRENGTH, MAX_STRENGTH);
        this.strength.setValue(DEFAULT_STRENGTH);
    }

    public Direction facing() {
        return this.getBlockState().getValue(SableTrackBlock.HORIZONTAL_FACING);
    }

    public SableTrackPart effectivePart() {
        return SableTrackPart.fromStack(this.heldItem);
    }

    public SableTrackRole effectiveRole() {
        return this.effectivePart().role();
    }

    @Override
    public float calculateStressApplied() {
        return this.lastStressApplied = this.effectiveRole() == SableTrackRole.DRIVE ? 8.0F : 0.0F;
    }

    // ---- physics ----

    public static void applyAllBatchedForces() {
        for (final SableTrackBlockEntity track : QUEUED_TRACKS) {
            if (!track.isRemoved() && Sable.HELPER.getContaining(track) instanceof final ServerSubLevel subLevel) {
                RigidBodyHandle.of(subLevel).applyForcesAndReset(track.forceTotal);
            }
        }
        QUEUED_TRACKS.clear();
    }

    @Override
    public void sable$physicsTick(final ServerSubLevel subLevel, final RigidBodyHandle handle, final double timeStep) {
        final SableTrackPart part = this.effectivePart();
        if (!part.appliesPhysics()) {
            return;
        }

        final Direction facing = this.facing();
        final Pose3d pose = subLevel.logicalPose();
        final Vec3 center = this.getTrackCenter(facing);
        final Vector3dc side = axis(facing, false);
        final Vector3dc forward = axis(facing, true);
        final boolean drive = part.role() == SableTrackRole.DRIVE;
        final boolean debug = TracksServerConfig.terrainDebugVisualizationEnabled();
        if (debug) {
            this.debugParticle(center, ParticleTypes.END_ROD);
        }

        // the wheels between the ones that carry the vehicle only follow the ground
        if (!drive && !this.carriesWeight(facing)) {
            return;
        }

        final double restDistance = drive ? part.radius() : SUSPENSION_REST_DISTANCE;
        final TerrainCastResult ground = this.castToTerrain(forward, pose, drive ? part.contactSamples() : 1, drive ? 0.35 : 1.0, drive, debug);
        final double groundDistance = ground.distance();
        if (groundDistance > restDistance + part.radius() + 0.25) {
            return;
        }

        this.queuedForcePos.set(center.x, center.y, center.z);
        final double normalMass = 1.0 / subLevel.getMassTracker().getInverseNormalMass(this.queuedForcePos, OrientedBoundingBox3d.UP);
        final double strength = this.strength.getValue();
        final double scaledStrength = strength * Math.min(normalMass / strength, 1.0) * 8.0;
        final double springStrength = scaledStrength * 40.0 * this.springMultiplier * (drive ? 0.4 : 1.0);
        final double dampingStrength = scaledStrength * 10.0 * this.dampingMultiplier * (drive ? 1.2 : 1.0);

        final Vector3d velocity = Sable.HELPER.getVelocity(this.level, JOMLConversion.toJOML(center));
        final Vector3d localVelocity = pose.transformNormalInverse(velocity);

        final double springLength = Mth.clamp(SUSPENSION_REST_DISTANCE / 6.0 + groundDistance - part.radius(), 0.0, restDistance);
        final double bumpStop = Math.max(0.0, part.radius() * 0.95 * this.bumpClearanceMultiplier - groundDistance);
        final double impulse = ((restDistance - springLength) * springStrength
                + bumpStop * springStrength * 4.0 * this.bumpForceMultiplier
                - localVelocity.y * dampingStrength) * timeStep;

        // a wheel deep in the ground must not throw the vehicle away
        final boolean buried = groundDistance < part.radius() * 0.35;
        final double maxImpulse = Math.max(drive ? 35.0 : 30.0, normalMass * 0.9) * this.maxImpulseMultiplier * (buried ? 0.2 : 1.0);

        Vec3 push = Vec3.atLowerCornerOf(ground.normal().getUnitVec3i()).scale(Mth.clamp(impulse, -maxImpulse, maxImpulse));
        if (ground.subLevel() != null) {
            push = ground.subLevel().logicalPose().transformNormal(push);
        }
        push = pose.transformNormalInverse(push);
        this.queuedForce.set(push.x, push.y, push.z);

        this.touchingFriction = this.friction(ground);
        final double grip = Math.min(this.touchingFriction, 1.0);
        final double brake = this.brake();
        final double rollingFriction = (0.075 + brake * 0.3) * grip * part.sideGripMultiplier();
        final float shaftSpeed = this.getSharedTrackSpeed(facing);
        final double driveSpeed = Math.abs(shaftSpeed) < 0.05F ? 0.0 : -shaftSpeed;

        this.queuedForce.fma((localVelocity.dot(forward) * -rollingFriction * scaledStrength * 2.0
                + driveSpeed * (1.0 - brake) * grip * 0.45 * part.driveMultiplier() * this.driveMultiplier) * timeStep, forward);
        this.queuedForce.fma(localVelocity.dot(side) * -0.6 * this.touchingFriction * scaledStrength * 2.0
                * part.sideGripMultiplier() * this.gripMultiplier * timeStep, side);

        if (this.queuedForce.lengthSquared() >= 1.0E-10) {
            this.forceTotal.applyImpulseAtPoint(subLevel, this.queuedForcePos, this.queuedForce);
            QUEUED_TRACKS.add(this);
        }
    }

    /**
     * Give a slight amount of friction even when at 0
     */
    private static double fudgeFriction(final double friction) {
        return friction < 1.0 ? 0.1 + 0.9 * friction : friction;
    }

    private double friction(final TerrainCastResult ground) {
        return ground.block() == null ? 1.0 : fudgeFriction(PhysicsBlockPropertyHelper.getFriction(this.level.getBlockState(ground.block())));
    }

    /**
     * @return how hard the redstone signal above brakes, from 0 to 1
     */
    private double brake() {
        return this.level.getSignal(this.getBlockPos().above(), Direction.UP) / 15.0;
    }

    /**
     * @return the axis of the wheel, or the direction in which it rolls
     */
    private static Vector3dc axis(final Direction facing, final boolean forward) {
        return facing.getAxis() == Direction.Axis.X == forward ? new Vector3d(0.0, 0.0, 1.0) : new Vector3d(1.0, 0.0, 0.0);
    }

    private Vec3 getTrackCenter(final Direction facing) {
        double height = -0.5;
        if (this.effectiveRole() == SableTrackRole.DRIVE) {
            height = this.isFrontEnd(facing) ? 0.35 : 0.25;
        }
        return Vec3.atCenterOf(this.getBlockPos().relative(facing))
                .add(Vec3.atLowerCornerOf(facing.getClockWise().getUnitVec3i()).scale(this.lateralOffset))
                .add(Vec3.atLowerCornerOf(facing.getUnitVec3i()).scale(this.longitudinalOffset))
                .add(0.0, this.heightOffset + height, 0.0);
    }

    /**
     * With more than three wheels in a row, every other one carries the vehicle
     */
    private boolean carriesWeight(final Direction facing) {
        final Direction along = facing.getClockWise();
        final int before = this.countSuspensions(along.getOpposite(), facing);
        final int after = this.countSuspensions(along, facing);
        return before + after < 3 || before == 0 || after == 0 || before % 2 == 0;
    }

    private int countSuspensions(final Direction direction, final Direction facing) {
        int count = 0;
        while (count < SCAN_RANGE && this.trackAt(direction, count + 1, facing) instanceof final SableTrackBlockEntity track && track.effectiveRole() == SableTrackRole.SUSPENSION) {
            count++;
        }
        return count;
    }

    private record TerrainCastResult(double distance, Direction normal, @Nullable SubLevel subLevel, @Nullable BlockPos block) {
        private static final TerrainCastResult MISS = new TerrainCastResult(NO_GROUND, Direction.UP, null, null);
    }

    /**
     * Looks for the closest ground under the wheel
     *
     * @param climb also look at the step in front of the wheel and behind it, and take steep faces for ground
     */
    private TerrainCastResult castToTerrain(final Vector3dc forward, final Pose3dc pose, final int samples, final double spacing, final boolean climb, final boolean debug) {
        final TerrainCaster caster = new TerrainCaster(this.getTrackCenter(this.facing()), pose, this.ownVehicle(), climb, debug);
        final Vec3 step = JOMLConversion.toMojang(forward);

        for (int i = -samples; i <= samples; i++) {
            caster.castDown(caster.center.add(step.scale(i * spacing)));
        }
        if (climb) {
            caster.castStep(step);
            caster.castStep(step.reverse());
        }
        return caster.closest;
    }

    /**
     * The structure this track is on, with everything attached to it
     */
    private Predicate<SubLevel> ownVehicle() {
        final SubLevel subLevel = Sable.HELPER.getContaining(this);
        if (subLevel == null) {
            return other -> false;
        }
        final Collection<SubLevel> connected = SubLevelHelper.getConnectedChain(subLevel);
        return connected::contains;
    }

    /**
     * Casts rays in the coordinates of the vehicle
     */
    private class TerrainCaster {
        private final Vec3 center;
        private final Pose3dc pose;
        private final Predicate<SubLevel> ownVehicle;
        private final boolean climb;
        private final boolean debug;
        private TerrainCastResult closest = TerrainCastResult.MISS;

        private TerrainCaster(final Vec3 center, final Pose3dc pose, final Predicate<SubLevel> ownVehicle, final boolean climb, final boolean debug) {
            this.center = center;
            this.pose = pose;
            this.ownVehicle = ownVehicle;
            this.climb = climb;
            this.debug = debug;
        }

        /**
         * Looks at what is on top of the step the wheel is about to hit
         */
        private void castStep(final Vec3 forward) {
            final Vec3 end = this.center.add(forward.scale(0.75));
            final BlockHitResult wall = this.clip(this.center, end);
            final boolean hit = wall.getType() != HitResult.Type.MISS;
            if (this.debug) {
                SableTrackBlockEntity.this.debugRay(this.center, hit ? wall.getLocation() : end, hit);
            }
            if (hit) {
                this.castDown(this.toLocal(wall.getLocation(), this.structureOf(wall)).add(forward.scale(0.15)));
            }
        }

        private void castDown(final Vec3 position) {
            final Vec3 start = position.add(0.0, 1.25, 0.0);
            final BlockHitResult hit = this.clip(start, position.subtract(0.0, 5.0, 0.0));
            final TerrainCastResult result = this.toGround(hit, position);
            if (this.debug) {
                SableTrackBlockEntity.this.debugRay(start, hit.getLocation(), result != TerrainCastResult.MISS);
            }
            if (result.distance() < this.closest.distance()) {
                this.closest = result;
            }
        }

        private TerrainCastResult toGround(final BlockHitResult hit, final Vec3 position) {
            if (hit.getType() == HitResult.Type.MISS) {
                return TerrainCastResult.MISS;
            }

            final SubLevel structure = this.structureOf(hit);
            final Vec3 local = this.toLocal(hit.getLocation(), structure);
            final double distance = Math.max(0.0, this.center.y - local.y);
            if (structure != null && local.y >= this.center.y - 1.0E-4
                    || position.distanceTo(local) < 0.05
                    || distance <= 1.0E-5 && local.y <= this.center.y) {
                return TerrainCastResult.MISS;
            }

            if (!this.climb) {
                final Vector3d normal = JOMLConversion.toJOML(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i()));
                if (structure != null) {
                    structure.logicalPose().transformNormal(normal);
                }
                if (this.pose.transformNormalInverse(normal).y < 0.5) {
                    return TerrainCastResult.MISS;
                }
            }
            return new TerrainCastResult(distance, hit.getDirection(), structure, hit.getBlockPos());
        }

        private @Nullable SubLevel structureOf(final BlockHitResult hit) {
            return Sable.HELPER.getContaining(SableTrackBlockEntity.this.level, hit.getLocation());
        }

        private Vec3 toLocal(final Vec3 hit, @Nullable final SubLevel structure) {
            return this.pose.transformPositionInverse(structure == null ? hit : structure.logicalPose().transformPosition(hit));
        }

        private BlockHitResult clip(final Vec3 from, final Vec3 to) {
            final ClipContext context = new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
            ((ClipContextExtension) context).sable$setSubLevelIgnoring(this.ownVehicle);
            return SableTrackBlockEntity.this.level.clip(context);
        }
    }

    private void debugParticle(final Vec3 pos, final ParticleOptions particle) {
        if (this.level instanceof final ServerLevel serverLevel) {
            serverLevel.sendParticles(particle, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private void debugRay(final Vec3 start, final Vec3 end, final boolean accepted) {
        for (int i = 0; i <= 8; i++) {
            this.debugParticle(start.lerp(end, i / 8.0), new DustParticleOptions(0x4CBFFF, 0.6F));
        }
        this.debugParticle(end, new DustParticleOptions(accepted ? 0x33FF33 : 0xFF3333, 1.0F));
    }

    // ---- movement ----

    @Override
    public void tick() {
        super.tick();
        this.lastLateralOffset = this.lateralOffset;
        this.lastLongitudinalOffset = this.longitudinalOffset;
        this.lastHeightOffset = this.heightOffset;

        if (!this.level.isClientSide()) {
            this.syncSuspensionModelState();
            return;
        }

        final SableTrackPart part = this.effectivePart();
        if (part.appliesPhysics()) {
            this.lastExtension = this.extension;
            this.extension = Mth.lerp(0.7, this.extension, this.computeExtension(part));
            this.roll(part);
        }
    }

    private double computeExtension(final SableTrackPart part) {
        if (part.role() == SableTrackRole.DRIVE) {
            return 0.0;
        }

        final SubLevel subLevel = Sable.HELPER.getContaining(this);
        if (subLevel == null) {
            return part.suspensionTravel();
        }

        final TerrainCastResult ground = this.castToTerrain(axis(this.facing(), true), subLevel.logicalPose(), part.contactSamples(), 0.35, false, false);
        final double extension = ground.distance() - part.radius();
        this.liftedUp = extension > part.suspensionTravel();
        this.touchingFriction = this.friction(ground);
        return Mth.clamp(extension, MIN_EXTENSION, part.suspensionTravel());
    }

    private void roll(final SableTrackPart part) {
        final Direction facing = this.facing();
        final double shaft = -this.getSharedTrackSpeed(facing) * Math.PI * 2.0 / 60.0 / 20.0 * (1.0 - this.brake());
        final double free = Mth.lerp(0.2, this.angularVelocity, shaft);
        final SubLevel subLevel = Sable.HELPER.getContaining(this);

        if (subLevel == null || this.liftedUp) {
            this.angularVelocity = free;
        } else {
            final Vector3d velocity = Sable.HELPER.getVelocity(this.level, JOMLConversion.toJOML(this.getTrackCenter(facing)));
            final double translation = subLevel.logicalPose().transformNormalInverse(velocity).div(20.0).dot(axis(facing, true));
            // slips on what is slippery
            this.angularVelocity = Mth.lerp(Math.min(this.touchingFriction, 1.0), free, translation / part.radius());
        }
        this.lastAngle = this.angle;
        this.angle += this.angularVelocity;
    }

    /**
     * @return the speed of the closest drive wheel of the track
     */
    public float getSharedTrackSpeed(final Direction facing) {
        if (this.effectiveRole() == SableTrackRole.DRIVE && Math.abs(this.getSpeed()) > 1.0E-4) {
            return this.wheelSpeed(facing);
        }
        if (this.level == null) {
            return 0.0F;
        }

        final Direction along = facing.getClockWise();
        for (int step = 1; step <= SCAN_RANGE; step++) {
            for (final Direction direction : new Direction[]{along, along.getOpposite()}) {
                final SableTrackBlockEntity track = this.trackAt(direction, step, facing);
                if (track != null && track.effectiveRole() == SableTrackRole.DRIVE && Math.abs(track.getSpeed()) > 1.0E-4) {
                    return track.wheelSpeed(facing);
                }
            }
        }
        return 0.0F;
    }

    private float wheelSpeed(final Direction facing) {
        return facing.getAxis() == Direction.Axis.X ? -this.getSpeed() : this.getSpeed();
    }

    // ---- the track ----

    /**
     * @return the mount of the same track that many blocks away, or null
     */
    public @Nullable SableTrackBlockEntity trackAt(final Direction direction, final int step, final Direction facing) {
        return this.level != null && this.level.getBlockEntity(this.getBlockPos().relative(direction, step)) instanceof final SableTrackBlockEntity track
                && track.facing() == facing ? track : null;
    }

    public boolean hasTrackNeighbor(final Direction side) {
        final SableTrackBlockEntity neighbor = this.trackAt(side, 1, this.facing());
        return neighbor != null && neighbor.effectivePart().appliesPhysics();
    }

    private boolean isFrontEnd(final Direction facing) {
        final Direction along = facing.getClockWise();
        return !this.hasTrackNeighbor(along) && this.hasTrackNeighbor(along.getOpposite());
    }

    private void forConnectedTrack(final Consumer<SableTrackBlockEntity> action) {
        final Direction facing = this.facing();
        final Direction along = facing.getClockWise();
        action.accept(this);
        for (final Direction direction : new Direction[]{along, along.getOpposite()}) {
            for (int step = 1; step <= SCAN_RANGE; step++) {
                final SableTrackBlockEntity track = this.trackAt(direction, step, facing);
                if (track == null) {
                    break;
                }
                action.accept(track);
            }
        }
    }

    private void changed() {
        this.setChanged();
        this.invalidateRenderBoundingBox();
        if (this.level != null && !this.level.isClientSide()) {
            this.sendData();
        }
    }

    // ---- settings ----

    public double adjustLateralOffset(final int direction) {
        final double value = step(this.lateralOffset, direction, MAX_SIDE_OFFSET);
        this.forOffsets(false, track -> track.lateralOffset = value);
        return value;
    }

    public double adjustLongitudinalOffset(final int direction) {
        final double value = step(this.longitudinalOffset, direction, MAX_SIDE_OFFSET);
        this.forOffsets(false, track -> track.longitudinalOffset = value);
        return value;
    }

    /**
     * The drive wheels keep their height: this is what makes the ends of the track climb
     */
    public double adjustHeightOffset(final int direction) {
        final double value = step(this.heightOffset, direction, MAX_HEIGHT_OFFSET);
        this.forOffsets(true, track -> track.heightOffset = value);
        return value;
    }

    private static double step(final double value, final int direction, final double max) {
        return Mth.clamp(Math.round(value / OFFSET_STEP + direction) * OFFSET_STEP, -max, max);
    }

    private void forOffsets(final boolean suspensionOnly, final Consumer<SableTrackBlockEntity> action) {
        this.forConnectedTrack(track -> {
            final SableTrackRole role = track.effectiveRole();
            if (track == this || role == SableTrackRole.SUSPENSION || !suspensionOnly && role == SableTrackRole.DRIVE) {
                action.accept(track);
                track.changed();
            }
        });
    }

    public double adjustTuning(final String key, final int direction) {
        if (key.equals("strength")) {
            final int value = Mth.clamp(this.strength.getValue() + direction * 5, MIN_STRENGTH, MAX_STRENGTH);
            this.applyStrength(value);
            return value;
        }

        final double step = key.equals("drive") ? 0.1 : 0.05;
        final double value = Mth.clamp(Math.round(this.getTuning(key) / step + direction) * step, SuspensionKeyItem.MIN_TUNING, SuspensionKeyItem.MAX_TUNING);
        this.applyTuning(key, value);
        return value;
    }

    public double getTuning(final String key) {
        return switch (key) {
            case "strength" -> this.strength.getValue();
            case "spring" -> this.springMultiplier;
            case "damping" -> this.dampingMultiplier;
            case "bump_clearance" -> this.bumpClearanceMultiplier;
            case "bump_force" -> this.bumpForceMultiplier;
            case "max_impulse" -> this.maxImpulseMultiplier;
            case "drive" -> this.driveMultiplier;
            case "grip" -> this.gripMultiplier;
            default -> 1.0;
        };
    }

    private void setTuning(final String key, final double value) {
        switch (key) {
            case "spring" -> this.springMultiplier = value;
            case "damping" -> this.dampingMultiplier = value;
            case "bump_clearance" -> this.bumpClearanceMultiplier = value;
            case "bump_force" -> this.bumpForceMultiplier = value;
            case "max_impulse" -> this.maxImpulseMultiplier = value;
            case "drive" -> this.driveMultiplier = value;
            case "grip" -> this.gripMultiplier = value;
            default -> {
                return;
            }
        }
        this.changed();
    }

    private void applyTuning(final String key, final double value) {
        this.forConnectedTrack(track -> track.setTuning(key, value));
    }

    private void applyStrength(final int value) {
        this.forConnectedTrack(track -> track.setStrength(value));
    }

    private void setStrength(final int value) {
        this.strength.setValue(value);
        this.changed();
    }

    /**
     * What the player chose on the board of the mount, for the setting picked on the key
     */
    void applyBoard(final SuspensionKeyItem.TuningMode mode, final int value) {
        if (mode == SuspensionKeyItem.TuningMode.STRENGTH) {
            this.applyStrength(Mth.clamp(value, MIN_STRENGTH, MAX_STRENGTH));
        } else {
            this.applyTuning(mode.key, SuspensionKeyItem.boardToTuning(value));
        }
    }

    public void resetConnectedTrack() {
        this.forConnectedTrack(track -> {
            track.springMultiplier = DEFAULT_SPRING;
            track.dampingMultiplier = DEFAULT_DAMPING;
            track.bumpClearanceMultiplier = DEFAULT_BUMP_CLEARANCE;
            track.bumpForceMultiplier = DEFAULT_BUMP_FORCE;
            track.maxImpulseMultiplier = DEFAULT_MAX_IMPULSE;
            track.driveMultiplier = 1.0;
            track.gripMultiplier = 1.0;
            track.lateralOffset = 0.0;
            track.longitudinalOffset = 0.0;
            track.heightOffset = 0.0;
            track.setStrength(DEFAULT_STRENGTH);
        });
    }

    /**
     * @param color null to wash the track
     * @return whether anything changed
     */
    public boolean applyBeltColorToConnectedTrack(@Nullable final DyeColor color) {
        final boolean[] changed = {false};
        this.forConnectedTrack(track -> {
            if (track.beltColor != color) {
                track.beltColor = color;
                track.changed();
                changed[0] = true;
            }
        });
        return changed[0];
    }

    public boolean isConnectedTrackDyed() {
        final boolean[] dyed = {false};
        this.forConnectedTrack(track -> dyed[0] |= track.beltColor != null);
        return dyed[0];
    }

    public @Nullable DyeColor getBeltColor() {
        return this.beltColor;
    }

    public boolean isVisualSuspensionHidden() {
        return this.visualSuspensionHidden;
    }

    public void toggleVisualSuspensionHidden() {
        this.visualSuspensionHidden = !this.visualSuspensionHidden;
        this.changed();
    }

    private void syncSuspensionModelState() {
        final BlockState state = this.getBlockState();
        final boolean suspension = this.effectiveRole() == SableTrackRole.SUSPENSION;
        if (state.getValue(SableTrackBlock.SUSPENSION_MODEL) != suspension) {
            this.level.setBlock(this.worldPosition, state.setValue(SableTrackBlock.SUSPENSION_MODEL, suspension), Block.UPDATE_CLIENTS);
        }
    }

    // ---- the wheel ----

    public ItemStack getHeldItem() {
        return this.heldItem;
    }

    public void setHeldItem(final ItemStack heldItem) {
        this.heldItem = heldItem;
        if (this.level != null && !this.level.isClientSide()) {
            this.syncSuspensionModelState();
            if (this.hasNetwork()) {
                this.getOrCreateNetwork().updateStressFor(this, this.calculateStressApplied());
            }
        }
        this.changed();
    }

    @Override
    public ItemRequirement getRequiredItems(final BlockState state) {
        final ItemRequirement requirement = super.getRequiredItems(state);
        return this.heldItem.isEmpty() ? requirement : requirement.union(new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, this.heldItem));
    }

    @Override
    public void clearContent() {
        this.heldItem = ItemStack.EMPTY;
    }

    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState oldState) {
        super.preRemoveSideEffects(pos, oldState);
        if (this.level != null && !this.heldItem.isEmpty()) {
            final BlockPos drop = pos.relative(oldState.getValue(SableTrackBlock.HORIZONTAL_FACING));
            Containers.dropItemStack(this.level, drop.getX(), drop.getY(), drop.getZ(), this.heldItem);
        }
    }

    // ---- rendering ----

    public double getLerpedExtension(final float partialTicks) {
        return Mth.lerp(partialTicks, this.lastExtension, this.extension);
    }

    public double getLerpedLateralOffset(final float partialTicks) {
        return Mth.lerp(partialTicks, this.lastLateralOffset, this.lateralOffset);
    }

    public double getLerpedLongitudinalOffset(final float partialTicks) {
        return Mth.lerp(partialTicks, this.lastLongitudinalOffset, this.longitudinalOffset);
    }

    public double getLerpedHeightOffset(final float partialTicks) {
        return Mth.lerp(partialTicks, this.lastHeightOffset, this.heightOffset);
    }

    /**
     * @return how far the wheel has rolled, in blocks, along the positive axis
     */
    public double getLerpedDistance(final float partialTicks) {
        return Mth.lerp(partialTicks, this.lastAngle, this.angle) * this.effectivePart().radius();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(this.getBlockPos()).inflate(3.0 + Math.abs(this.lateralOffset) + Math.abs(this.longitudinalOffset));
    }

    // ---- saving ----

    @Override
    protected void write(final ValueOutput view, final boolean clientPacket) {
        view.putDouble("LateralOffset", this.lateralOffset);
        view.putDouble("LongitudinalOffset", this.longitudinalOffset);
        view.putDouble("HeightOffset", this.heightOffset);
        view.putDouble("SpringMultiplier", this.springMultiplier);
        view.putDouble("DampingMultiplier", this.dampingMultiplier);
        view.putDouble("BumpClearanceMultiplier", this.bumpClearanceMultiplier);
        view.putDouble("BumpForceMultiplier", this.bumpForceMultiplier);
        view.putDouble("MaxImpulseMultiplier", this.maxImpulseMultiplier);
        view.putDouble("DriveMultiplier", this.driveMultiplier);
        view.putDouble("GripMultiplier", this.gripMultiplier);
        view.putBoolean("VisualSuspensionHidden", this.visualSuspensionHidden);
        view.storeNullable("BeltColor", DyeColor.CODEC, this.beltColor);
        view.store("HeldTrackItem", ItemStack.OPTIONAL_CODEC, this.heldItem);
        super.write(view, clientPacket);
    }

    @Override
    protected void read(final ValueInput view, final boolean clientPacket) {
        this.lateralOffset = view.getDoubleOr("LateralOffset", 0.0);
        this.longitudinalOffset = view.getDoubleOr("LongitudinalOffset", 0.0);
        this.heightOffset = view.getDoubleOr("HeightOffset", 0.0);
        this.springMultiplier = view.getDoubleOr("SpringMultiplier", DEFAULT_SPRING);
        this.dampingMultiplier = view.getDoubleOr("DampingMultiplier", DEFAULT_DAMPING);
        this.bumpClearanceMultiplier = view.getDoubleOr("BumpClearanceMultiplier", DEFAULT_BUMP_CLEARANCE);
        this.bumpForceMultiplier = view.getDoubleOr("BumpForceMultiplier", DEFAULT_BUMP_FORCE);
        this.maxImpulseMultiplier = view.getDoubleOr("MaxImpulseMultiplier", DEFAULT_MAX_IMPULSE);
        this.driveMultiplier = view.getDoubleOr("DriveMultiplier", 1.0);
        this.gripMultiplier = view.getDoubleOr("GripMultiplier", 1.0);
        this.visualSuspensionHidden = view.getBooleanOr("VisualSuspensionHidden", false);
        this.beltColor = view.read("BeltColor", DyeColor.CODEC).orElse(null);
        this.heldItem = view.read("HeldTrackItem", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        if (clientPacket) {
            this.invalidateRenderBoundingBox();
        }
        super.read(view, clientPacket);
    }
}
