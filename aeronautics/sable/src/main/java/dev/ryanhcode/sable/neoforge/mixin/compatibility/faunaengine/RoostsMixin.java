package dev.ryanhcode.sable.neoforge.mixin.compatibility.faunaengine;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Finds the roosts of the sub-levels around too.
 */
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.roost.Roosts", remap = false)
public class RoostsMixin {

    @WrapMethod(method = "nearest")
    private static List<BlockPos> sable$nearestOnSubLevels(final ServerLevel level, final BlockPos origin, final int radius, final int limit, final Operation<List<BlockPos>> original) {
        final List<BlockPos> inWorld = original.call(level, origin, radius, limit);
        final Vec3 center = Vec3.atCenterOf(origin);
        List<BlockPos> all = null;

        for (final SubLevel subLevel : Sable.HELPER.getAllIntersecting(level, new BoundingBox3d(new AABB(origin).inflate(radius)))) {
            final BlockPos originInPlot = BlockPos.containing(subLevel.logicalPose().transformPositionInverse(center));

            for (final BlockPos roost : original.call(level, originInPlot, radius, limit)) {
                if (Sable.HELPER.getContaining(level, roost) == subLevel) {
                    if (all == null) {
                        all = new ArrayList<>(inWorld);
                    }
                    all.add(roost);
                }
            }
        }

        if (all == null) {
            return inWorld;
        }

        all.sort(Comparator.comparingDouble(roost -> Sable.HELPER.projectOutOfSubLevel(level, Vec3.atCenterOf(roost)).distanceToSqr(center)));
        return all.size() > limit ? List.copyOf(all.subList(0, limit)) : all;
    }
}
