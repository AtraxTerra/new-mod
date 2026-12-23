package dev.ryanhcode.sable.neoforge.mixin.entity.entity_swimming;

import dev.ryanhcode.sable.ActiveSableCompanion;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.math.LevelReusedVectors;
import dev.ryanhcode.sable.api.math.OrientedBoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension;
import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.LevelExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityFluidInteraction;
import org.spongepowered.asm.mixin.Unique;

/**
 * Takes into account fluids on sub-levels, on top of those of the level.
 */
@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionMixin {

    @Shadow
    private EntityFluidInteraction.Tracker getTrackerFor(final FluidType fluid) {
        throw new AssertionError();
    }

    @Inject(method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)V", at = @At("TAIL"))
    private void sable$addSubLevelFluids(final Entity entity, final Predicate<FluidType> typePushPredicate, final CallbackInfo ci) {
        final AABB aabb = entity.getFluidInteractionBox();
        if (aabb == null) {
            return;
        }

        final Level level = entity.level();
        final ActiveSableCompanion helper = Sable.HELPER;
        final BoundingBox3d globalBounds = new BoundingBox3d(aabb);
        final BoundingBox3d localBounds = new BoundingBox3d();
        final Iterable<SubLevel> intersecting = helper.getAllIntersecting(level, globalBounds);

        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        final Vector3d playerCenter = new Vector3d();
        final Vector3d playerSize = new Vector3d();
        final Quaterniond playerOrientation = new Quaterniond();

        for (final SubLevel subLevel : intersecting) {
            final Pose3dc pose = subLevel.lastPose();
            globalBounds.transformInverse(pose, localBounds);

            final LevelReusedVectors jomlSink = ((LevelExtension) level).sable$getJOMLSink();
            final Quaterniond localPlayerBox = pose.orientation().conjugate(playerOrientation);

            final double yaw = SubLevelEntityCollision.getHitBoxYaw(pose);
            localPlayerBox.rotateY(yaw);

            final OrientedBoundingBox3d playerBox = new OrientedBoundingBox3d(pose.transformPositionInverse(globalBounds.center(playerCenter)), globalBounds.size(playerSize), localPlayerBox, jomlSink);
            final OrientedBoundingBox3d fluidBox = new OrientedBoundingBox3d(new Vector3d(), new Vector3d(1.0), JOMLConversion.QUAT_IDENTITY, jomlSink);

            final int minX = Mth.floor(localBounds.minX);
            final int maxX = Mth.ceil(localBounds.maxX);
            final int minY = Mth.floor(localBounds.minY);
            final int maxY = Mth.ceil(localBounds.maxY);
            final int minZ = Mth.floor(localBounds.minZ);
            final int maxZ = Mth.ceil(localBounds.maxZ);

            this.sable$checkEyes(level, pose, entity.getEyePosition());

            double minYVertex = Float.MAX_VALUE;
            boolean hasComputedMinYVertex = false;

            for (int x = minX; x < maxX; x++) {
                for (int y = minY; y < maxY; y++) {
                    for (int z = minZ; z < maxZ; z++) {
                        mutableBlockPos.set(x, y, z);
                        final FluidState fluidState = level.getFluidState(mutableBlockPos);
                        final FluidType fluidType = fluidState.getFluidType();

                        if (!fluidType.isAir()) {
                            final double fluidLevelY = (float) y + fluidState.getHeight(level, mutableBlockPos);

                            if (!hasComputedMinYVertex) {
                                final Vector3d[] vertices = playerBox.vertices(jomlSink.a);

                                for (final Vector3d vertex : vertices) {
                                    minYVertex = Math.min(minYVertex, vertex.y);
                                }

                                hasComputedMinYVertex = true;
                            }

                            if (fluidLevelY >= minYVertex) {
                                fluidBox.getPosition().set(x + 0.5, y + 0.5, z + 0.5);

                                if (!(OrientedBoundingBox3d.sat(playerBox, fluidBox).lengthSquared() > 0.0))
                                    continue;

                                final EntityFluidInteraction.Tracker tracker = this.getTrackerFor(fluidType);
                                tracker.idleTicks = 0;
                                tracker.height = Math.max(fluidLevelY - minYVertex, tracker.height);

                                if (Sable.HELPER.getTrackingSubLevel(entity) == null && helper.getContaining(entity) != subLevel) {
                                    ((EntityMovementExtension) entity).sable$setTrackingSubLevel(subLevel);
                                }

                                if (typePushPredicate.test(fluidType)) {
                                    Vec3 flowVec = fluidState.getFlow(level, mutableBlockPos);

                                    if (tracker.height < 0.4) {
                                        flowVec = flowVec.scale(tracker.height);
                                    }

                                    flowVec = pose.transformNormal(flowVec);

                                    tracker.accumulateCurrent(flowVec);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Unique
    private void sable$checkEyes(final Level level, final Pose3dc pose, final Vec3 globalEyePos) {
        final Vec3 localEyePos = pose.transformPositionInverse(globalEyePos);
        final BlockPos blockPos = BlockPos.containing(localEyePos);
        final FluidState fluidState = level.getFluidState(blockPos);

        if (!fluidState.isEmpty() && blockPos.getY() + fluidState.getHeight(level, blockPos) > localEyePos.y) {
            final EntityFluidInteraction.Tracker tracker = this.getTrackerFor(fluidState.getFluidType());
            tracker.idleTicks = 0;
            tracker.eyesInside = true;
        }
    }
}
