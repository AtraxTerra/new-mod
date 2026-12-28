package fr.atraxterra.createntm.engine;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blocks.multiblock.MultiblockCellBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.interfaces.RigidPistonStructure;
import com.zurrtum.create.api.contraption.BlockMovementChecks;
import com.zurrtum.create.api.contraption.BlockMovementChecks.CheckResult;
import com.zurrtum.create.content.contraptions.StructureTransform;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * The big machines of NTM on the contraptions of Create.
 *
 * <p>Such a machine is one core with its block entity and many cells without any, which find their core in an index of the chunk. NTM
 * moves the whole machine when a piston pushes it, and the index follows because the game says that the blocks are only moving. A
 * contraption has to do the same: take all of it, and not let NTM believe that it is being broken or placed.
 */
public final class RigidMachines {
    private RigidMachines() {
    }

    public static void register() {
        // Create leaves the blocks without collision behind: a few machines have such cells.
        BlockMovementChecks.registerMovementNecessaryCheck((state, level, pos) ->
            state.getBlock() instanceof RigidPistonStructure ? CheckResult.SUCCESS : CheckResult.PASS);
        BlockMovementChecks.registerAttachedCheck(RigidMachines::attached);
    }

    private static boolean isCore(BlockState state) {
        return state.getBlock() instanceof MultiblockCoreBlock core && !core.isCellState(state);
    }

    /** Most cells are blocks of their own; a column of an RBMK is made of one block, cells included. */
    private static boolean isCell(BlockState state) {
        return state.getBlock() instanceof MultiblockCellBlock || state.getBlock() instanceof MultiblockCoreBlock core && core.isCellState(state);
    }

    private static CheckResult attached(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (!(state.getBlock() instanceof RigidPistonStructure structure)) {
            return CheckResult.PASS;
        }
        BlockPos next = pos.relative(direction);
        if (!(level.getBlockState(next).getBlock() instanceof RigidPistonStructure other)) {
            return CheckResult.PASS;
        }
        BlockPos core = structure.rigidStructureCore(level, pos);
        return core != null && core.equals(other.rigidStructureCore(level, next)) ? CheckResult.SUCCESS : CheckResult.PASS;
    }

    /** The cells of a machine come with its core: a plan of Create does not place them one by one. */
    public static boolean isLoose(BlockState state) {
        return isCell(state);
    }

    /** Whether a plan may put this core here: all of its cells must be allowed to take their place. */
    public static boolean hasRoom(Level level, BlockPos pos, BlockState state, BiPredicate<BlockPos, BlockState> mayReplace) {
        if (!isCore(state)) {
            return true;
        }
        MultiblockCoreBlock core = (MultiblockCoreBlock) state.getBlock();
        boolean[] room = {true};
        core.visitBulkCells(level, pos, MultiblockCoreBlock.coreFacing(state), cell -> {
            BlockState there = level.getBlockState(cell);
            room[0] &= !level.isOutsideBuildHeight(cell)
                && (there.canBeReplaced() || there.getDestroySpeed(level, cell) >= 0 && mayReplace.test(cell, there));
        });
        return room[0];
    }

    /** A core was put down by a plan: the rest of the machine follows. */
    public static void built(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (level instanceof ServerLevel server && isCore(state)) {
            ((MultiblockCoreBlock) state.getBlock()).fillSpace(server, pos, MultiblockCoreBlock.coreFacing(state));
        }
    }

    /**
     * The machines are back in the world. The index of their cells is written when the core arrives: once more, now that all of them are
     * there. A few machines are not the same from every side, like the fracking tower: turned, they need other cells than the ones they had.
     */
    public static void landed(Level level, Map<BlockPos, StructureBlockInfo> blocks, StructureTransform transform) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Set<BlockPos> cells = new HashSet<>();
        Map<BlockPos, MultiblockCoreBlock> cores = new HashMap<>();
        for (StructureBlockInfo info : blocks.values()) {
            BlockPos at = transform.apply(info.pos());
            if (isCore(info.state()) && server.getBlockState(at).is(info.state().getBlock())) {
                cores.put(at, (MultiblockCoreBlock) info.state().getBlock());
            } else if (isCell(info.state())) {
                cells.add(at);
            }
        }
        cores.forEach((at, core) -> {
            Direction facing = MultiblockCoreBlock.coreFacing(server.getBlockState(at));
            List<BlockPos> missing = new ArrayList<>();
            core.visitBulkCells(server, at, facing, cell -> {
                if (!cells.remove(cell) || !core.isCellOf(server.getBlockState(cell))) {
                    missing.add(cell);
                }
            });
            if (!missing.isEmpty() && missing.stream().allMatch(cell -> server.getBlockState(cell).canBeReplaced())) {
                core.fillSpace(server, at, facing);
            } else {
                core.reindexLoadedCells(server, at);
            }
        });
        for (BlockPos left : cells) {
            if (isCell(server.getBlockState(left))) {
                server.setBlock(left, server.getFluidState(left).createLegacyBlock(), Block.UPDATE_ALL);
            }
        }
    }

    /**
     * A machine of NTM stands upright: turned over by a bearing on a wall, it cannot be put back. It comes off as an item, with what it held.
     */
    public static void dropTipped(Level level, Map<BlockPos, StructureBlockInfo> blocks, StructureTransform transform) {
        if (transform.rotationAxis == null || transform.rotationAxis == Direction.Axis.Y || transform.rotation == Rotation.NONE
            || !(level instanceof ServerLevel server)) {
            return;
        }
        List<StructureBlockInfo> cores = new ArrayList<>();
        for (Iterator<StructureBlockInfo> all = blocks.values().iterator(); all.hasNext(); ) {
            StructureBlockInfo info = all.next();
            if (isCore(info.state())) {
                cores.add(info);
                all.remove();
            } else if (isCell(info.state())) {
                all.remove();
            }
        }
        for (StructureBlockInfo info : cores) {
            BlockPos at = transform.apply(info.pos());
            BlockEntity held = info.nbt() == null ? null : BlockEntity.loadStatic(at, info.state(), info.nbt(), server.registryAccess());
            if (held != null) {
                held.setLevel(server);
            }
            Block.dropResources(info.state(), server, at, held);
            if (held instanceof MachineBlockEntity machine) {
                machine.spillInventory(at);
            } else if (held instanceof Container container) {
                Containers.dropContents(server, at, container);
            }
        }
    }
}
