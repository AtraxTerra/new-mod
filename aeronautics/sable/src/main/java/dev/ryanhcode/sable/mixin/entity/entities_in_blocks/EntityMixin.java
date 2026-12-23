package dev.ryanhcode.sable.mixin.entity.entities_in_blocks;

import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import java.util.List;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Shadow
    public abstract boolean isAlive();

    @Shadow
    public abstract AABB getBoundingBox();

    @Shadow
    private Level level;

    @Shadow
    protected abstract void onInsideBlock(BlockState blockState);

    @Shadow
    protected abstract boolean isAffectedByBlocks();

    @Inject(method = "checkInsideBlocks(Ljava/util/List;Lnet/minecraft/world/entity/InsideBlockEffectApplier$StepBasedCollector;)V", at = @At("TAIL"))
    private void sable$checkInsideSubLevelBlocks(final List<Entity.Movement> movements, final InsideBlockEffectApplier.StepBasedCollector effectCollector, final CallbackInfo ci) {
        if (!this.isAffectedByBlocks()) {
            return;
        }

        final AABB bounds = this.getBoundingBox();

        final BoundingBox3d localBounds = new BoundingBox3d(bounds);
        for (final SubLevel intersecting : Sable.HELPER.getAllIntersecting(this.level, new BoundingBox3d(bounds))) {
            localBounds.set(bounds);
            localBounds.transformInverse(intersecting.logicalPose(), localBounds);
            final BlockPos minPos = BlockPos.containing(localBounds.minX + 1.0E-7, localBounds.minY + 1.0E-7, localBounds.minZ + 1.0E-7);
            final BlockPos maxPos = BlockPos.containing(localBounds.maxX - 1.0E-7, localBounds.maxY - 1.0E-7, localBounds.maxZ - 1.0E-7);

            if (this.level.hasChunksAt(minPos, maxPos)) {
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for (int i = minPos.getX(); i <= maxPos.getX(); i++) {
                    for (int j = minPos.getY(); j <= maxPos.getY(); j++) {
                        for (int k = minPos.getZ(); k <= maxPos.getZ(); k++) {
                            if (!this.isAlive()) {
                                return;
                            }

                            mutableBlockPos.set(i, j, k);
                            final BlockState blockState = this.level.getBlockState(mutableBlockPos);

                            if (blockState.isAir()) {
                                continue;
                            }

                            try {
                                final Entity self = (Entity) (Object) this;
                                final VoxelShape insideShape = blockState.getEntityInsideCollisionShape(this.level, mutableBlockPos, self);

                                if (insideShape == Shapes.block() || sable$intersects(insideShape, mutableBlockPos, localBounds)) {
                                    blockState.entityInside(this.level, mutableBlockPos, self, effectCollector, true);
                                    this.onInsideBlock(blockState);
                                }

                                final FluidState fluidState = blockState.getFluidState();
                                if (!fluidState.isEmpty() && j + fluidState.getHeight(this.level, mutableBlockPos) >= localBounds.minY) {
                                    fluidState.entityInside(this.level, mutableBlockPos, self, effectCollector);
                                }
                            } catch (final Throwable var12) {
                                final CrashReport crashReport = CrashReport.forThrowable(var12, "Colliding entity with block");
                                final CrashReportCategory crashReportCategory = crashReport.addCategory("Block being collided with");
                                CrashReportCategory.populateBlockDetails(crashReportCategory, this.level, mutableBlockPos, blockState);
                                throw new ReportedException(crashReport);
                            }
                        }
                    }
                }
            }
        }
    }

    @Unique
    private static boolean sable$intersects(final VoxelShape shape, final BlockPos pos, final BoundingBox3d bounds) {
        for (final AABB box : shape.toAabbs()) {
            if (box.move(pos).intersects(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ)) {
                return true;
            }
        }

        return false;
    }
}
