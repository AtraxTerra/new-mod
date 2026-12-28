package fr.atraxterra.createntm.arm;

import com.hbm.capability.CapabilityBlock;
import com.hbm.interfaces.RigidPistonStructure;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import fr.atraxterra.createntm.network.Networks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jspecify.annotations.Nullable;

/** The mechanical arm of Create on the machines of NTM and AE2: any block of the machine will do, the arm finds its door by itself. */
public final class MachineArmType extends ArmInteractionPointType {
    @Override
    public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
        return door(level, pos, state) != null;
    }

    @Override
    public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
        return new MachineArmPoint(this, level, pos, state);
    }

    /** After the types of Create. */
    @Override
    public int getPriority() {
        return -100;
    }

    /** Where the items go in and out of the machine at this place, starting with the block itself. */
    static @Nullable Door door(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof RigidPistonStructure structure) {
            Door here = doorAt(level, pos);
            if (here != null) {
                return here;
            }
            BlockPos core = structure.rigidStructureCore(level, pos);
            if (core == null) {
                return null;
            }
            Door nearest = null;
            for (BlockPos cell : structure.rigidStructureBlocks(level, core)) {
                if (nearest == null || cell.distSqr(pos) < nearest.pos.distSqr(pos)) {
                    Door door = doorAt(level, cell);
                    nearest = door == null ? nearest : door;
                }
            }
            return nearest;
        }
        return state.getBlock() instanceof CapabilityBlock || Networks.AE2.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace())
            ? doorAt(level, pos) : null;
    }

    static @Nullable Door doorAt(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (level.getCapability(Capabilities.Item.BLOCK, pos, side) != null) {
                return new Door(pos.immutable(), side);
            }
        }
        return null;
    }

    record Door(BlockPos pos, Direction side) {
        boolean opens(Level level) {
            return level.isLoaded(this.pos) && level.getCapability(Capabilities.Item.BLOCK, this.pos, this.side) != null;
        }
    }
}
