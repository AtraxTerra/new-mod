package dev.eriksonn.aeronautics.client.behaviour;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The boxes are on the slopes around the vent, which count as its top
 */
public class SteamVentValueBox extends HotAirBurnerValueBox {

    private final BlockEntity be;

    public SteamVentValueBox(final BlockEntity be) {
        this.be = be;
    }

    /**
     * @return where the player looks at the vent, from its center
     */
    private @Nullable Vec3 getLocalHit() {
        return Minecraft.getInstance().hitResult instanceof final BlockHitResult target
                ? target.getLocation().subtract(Vec3.atCenterOf(this.be.getBlockPos()))
                : null;
    }

    @Override
    public void fromSide(final Direction direction) {
        super.fromSide(direction);

        final Vec3 hit = direction == Direction.UP ? this.getLocalHit() : null;
        if (hit != null && hit.y < 0.4) {
            super.fromSide(Direction.getApproximateNearest(hit.x, 0, hit.z));
        }
    }

    @Override
    protected Vec3 getSouthLocation() {
        return VecHelper.voxelSpace(8, 8, 12);
    }

    @Override
    protected boolean isSideActive(final BlockState state, final Direction direction) {
        final Vec3 hit = direction == Direction.UP ? this.getLocalHit() : null;
        return hit == null || hit.y < 0.4;
    }

    @Override
    public void rotate(final BlockState state, final PoseStack ms) {
        final float yRot = AngleHelper.horizontalAngle(this.getSide()) + 180;
        final float xRot = this.getSide() == Direction.UP ? 90 : this.getSide() == Direction.DOWN ? 270 : 0;

        TransformStack.of(ms)
                .rotateYDegrees(yRot)
                .rotateXDegrees(xRot + 22.5f);
    }
}
