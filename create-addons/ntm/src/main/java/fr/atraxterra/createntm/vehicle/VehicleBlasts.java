package fr.atraxterra.createntm.vehicle;

import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.explosion.vanillant.ExplosionBlockSelector;
import com.hbm.explosion.vanillant.interfaces.ExplosionBlockProcessor;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.hbm.PlotView;
import dev.ryanhcode.sable.sublevel.SubLevel;
import fr.atraxterra.createntm.engine.RigidMachines;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/**
 * The bombs of NTM and the vehicles of Create: Aeronautics.
 *
 * <p>The blocks of a vehicle are kept millions of blocks away from the place where it is seen. A bomb on a vehicle went off over there: what
 * stood around the vehicle was looked for through all of these blocks, chunk after chunk, and the server never came back. It goes off where
 * the vehicle is instead. And the blast of a bomb reaches the vehicles around, as the one of TNT does.
 */
public final class VehicleBlasts {
    /** How far a ray of NTM goes in the open, for a blast of one: it leaves with 1.3 at most and loses 0.225 every 0.3 blocks. */
    private static final double REACH = 1.75;

    private VehicleBlasts() {
    }

    /** The vehicle which has this place in its blocks, null for a place of the level itself. */
    public static SubLevel carrier(Level level, Vec3 place) {
        return Sable.HELPER.getContaining(level, place);
    }

    /** The same place where the vehicle is; itself if it is not on one. */
    public static Vec3 inLevel(Level level, Vec3 place) {
        SubLevel vehicle = carrier(level, place);
        return vehicle == null ? place : vehicle.logicalPose().transformPosition(place);
    }

    public static Vec3 inLevel(Level level, double x, double y, double z) {
        return inLevel(level, new Vec3(x, y, z));
    }

    /** Does something to the entities around a place of a vehicle: from the level, where they are. */
    public static void outside(Level level, Vec3 place, Consumer<Vec3> action) {
        Vec3 at = inLevel(level, place);
        // a machine at work on a vehicle sees the entities moved to its blocks: not here
        PlotView.run(level, BlockPos.containing(at), () -> action.accept(at));
    }

    public static void outside(Level level, BlockPos place, Consumer<BlockPos> action) {
        if (carrier(level, Vec3.atCenterOf(place)) == null) {
            action.accept(place);
        } else {
            outside(level, Vec3.atCenterOf(place), at -> action.accept(BlockPos.containing(at)));
        }
    }

    /** Does something to the blocks around a place: the ones of the level, and the ones of the vehicles which are there. */
    public static void everywhere(Level level, BlockPos place, double reach, Consumer<BlockPos> action) {
        Vec3 at = inLevel(level, Vec3.atCenterOf(place));
        action.accept(BlockPos.containing(at));
        for (SubLevel vehicle : around(level, at, reach)) {
            action.accept(BlockPos.containing(vehicle.logicalPose().transformPositionInverse(at)));
        }
    }

    /** A blast in the level also breaks the vehicles it reaches. */
    public static void reach(ComposableExplosion blast, ExplosionBlockSelector selector, ExplosionBlockProcessor handler) {
        ServerLevel level = blast.level();
        Vec3 at = blast.center();
        for (SubLevel vehicle : around(level, at, blast.radius() * REACH + 1)) {
            new Echo(blast).strike(vehicle.logicalPose().transformPositionInverse(at), selector, handler);
        }
    }

    /** The fireball of a nuclear bomb leaves nothing of a vehicle within this distance. */
    public static void engulf(ServerLevel level, Vec3 at, double radius, Entity bomb) {
        for (SubLevel vehicle : around(level, at, radius)) {
            new Echo(level, at, (float) radius, bomb).swallow(vehicle);
        }
    }

    /** A list of its own: a vehicle which is broken in two or lost is not in the one of Sable any more. */
    private static List<SubLevel> around(Level level, Vec3 at, double reach) {
        List<SubLevel> vehicles = new ArrayList<>();
        Sable.HELPER.getAllIntersecting(level, new BoundingBox3d(new AABB(at, at).inflate(reach))).forEach(vehicles::add);
        return vehicles;
    }

    /**
     * What a blast does to the blocks of a vehicle: only that, the entities and the noise are the affair of the blast itself. It says that it
     * is where the blast is, which matters to whoever protects a place, and lists the blocks of the vehicle.
     */
    private static final class Echo extends ComposableExplosion {
        Echo(ComposableExplosion blast) {
            super(blast.level(), blast.getX(), blast.getY(), blast.getZ(), blast.radius(), blast.getDirectSourceEntity());
        }

        Echo(ServerLevel level, Vec3 at, float radius, Entity bomb) {
            super(level, at.x, at.y, at.z, radius, bomb);
        }

        void swallow(SubLevel vehicle) {
            BoundingBox3ic box = vehicle.getPlot().getBoundingBox();
            if (box == null) {
                return;
            }
            Vec3 centre = vehicle.logicalPose().transformPositionInverse(center());
            Set<BlockPos> burnt = new HashSet<>();
            for (BlockPos cell : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                if (cell.distToCenterSqr(centre) < (double) radius() * radius() && !level().getBlockState(cell).isAir()) {
                    burnt.add(cell.immutable());
                }
            }
            if (burnt.isEmpty()) {
                return;
            }
            adopt(burnt);
            EventHooks.onExplosionDetonate(level(), this, new ArrayList<>(), getBlockSnapshot());
            int silently = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;
            RigidMachines.whileMoving(() -> cells.forEach(cell -> level().setBlock(cell, Blocks.AIR.defaultBlockState(), silently)));
        }

        void strike(Vec3 centre, ExplosionBlockSelector selector, ExplosionBlockProcessor handler) {
            blockProcessor(handler);
            adopt(selector.select(this, level(), centre.x, centre.y, centre.z, radius()));
            cells.removeIf(cell -> level().getBlockState(cell).isAir());
            if (cells.isEmpty()) {
                return;
            }
            adopt(cells);
            EventHooks.onExplosionDetonate(level(), this, new ArrayList<>(), getBlockSnapshot());
            if (!cells.isEmpty()) {
                handler.process(this, level(), centre.x, centre.y, centre.z, cells);
            }
        }
    }
}
