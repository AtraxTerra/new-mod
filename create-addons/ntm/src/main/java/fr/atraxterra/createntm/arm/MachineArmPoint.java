package fr.atraxterra.createntm.arm;

import com.zurrtum.create.content.kinetics.mechanicalArm.ArmAngleTarget;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.zurrtum.create.foundation.item.ItemHelper;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A machine of NTM in reach of an arm. */
final class MachineArmPoint extends ArmInteractionPoint {
    private MachineArmType.@Nullable Door door;
    private @Nullable Supplier<@Nullable Container> store;

    MachineArmPoint(MachineArmType type, Level level, BlockPos pos, BlockState state) {
        super(type, level, pos, state);
    }

    /** Asked before every movement: the door is only looked for again when it is gone. */
    @Override
    public boolean isValid() {
        if (this.door == null || !this.door.opens(this.level)) {
            this.updateCachedState();
            this.door = MachineArmType.door(this.level, this.pos, this.cachedState);
            this.store = null;
        }
        return this.door != null;
    }

    @Override
    protected @Nullable Container getHandler(ArmBlockEntity arm) {
        if (!(this.level instanceof ServerLevel server) || !this.isValid()) {
            return null;
        }
        if (this.store == null) {
            this.store = ItemHelper.getInventoryCache(server, this.door.pos(), this.door.side(), (be, side) -> !arm.isRemoved());
        }
        return this.store.get();
    }

    /** The claw comes from above when the block is free there, else on the side of the arm. */
    @Override
    public ArmAngleTarget getTargetAngles(BlockPos arm, boolean ceiling) {
        if (this.cachedAngles == null) {
            Direction from = Direction.UP;
            if (!this.level.getBlockState(this.pos.above()).isAir()) {
                Vec3 way = Vec3.atLowerCornerOf(arm.subtract(this.pos));
                from = Direction.getApproximateNearest(way.x, 0, way.z);
            }
            Vec3 at = Vec3.atCenterOf(this.pos).add(Vec3.atLowerCornerOf(from.getUnitVec3i()).scale(0.5));
            this.cachedAngles = new ArmAngleTarget(arm, at, from.getOpposite(), ceiling);
        }
        return this.cachedAngles;
    }
}
