package dev.ryanhcode.sable.mixin.entity.entity_pathfinding;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.RandomPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(RandomPos.class)
public class RandomPosMixin {

    /**
     * @author RyanH
     * @reason Wandering on sub-levels
     */
    @Overwrite
    public static BlockPos generateRandomPosTowardDirection(final PathfinderMob mob, final double distance, final RandomSource random, final BlockPos pos) {
        final SubLevel trackingSubLevel = Sable.HELPER.getTrackingSubLevel(mob);
        Vec3 effectiveMobPos = mob.position();

        if (trackingSubLevel != null) {
            effectiveMobPos = trackingSubLevel.logicalPose().transformPositionInverse(effectiveMobPos);
        }

        double ox = pos.getX();
        double oz = pos.getZ();
        if (mob.hasHome() && distance > 1.0) {
            final BlockPos home = mob.getHomePosition();
            final double offsetX = random.nextDouble() * distance / 2.0;
            final double offsetZ = random.nextDouble() * distance / 2.0;
            ox += effectiveMobPos.x() > home.getX() ? -offsetX : offsetX;
            oz += effectiveMobPos.z() > home.getZ() ? -offsetZ : offsetZ;
        }

        return BlockPos.containing(ox + effectiveMobPos.x(), pos.getY() + effectiveMobPos.y(), oz + effectiveMobPos.z());
    }

}
