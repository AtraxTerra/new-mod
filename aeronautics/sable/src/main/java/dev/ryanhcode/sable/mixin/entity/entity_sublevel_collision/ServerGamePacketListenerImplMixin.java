package dev.ryanhcode.sable.mixin.entity.entity_sublevel_collision;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {

    @Shadow public ServerPlayer player;

    // TODO: make this check if they're standing on a sub-level instead of disabling the check
    @Redirect(method = "handleMovePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isCreative()Z"))
    private boolean sable$ignoreCreativeModeForSubLevelCollision(final ServerPlayer instance) {
        return true;
    }

    /**
     * Vehicles that do not move through the collisions of vanilla only have this check to not be kicked for floating.
     */
    @ModifyReturnValue(method = "noBlocksAround", at = @At("RETURN"))
    private boolean sable$checkBlocksOfSubLevels(final boolean original, final Entity entity) {
        if (!original) {
            return false;
        }

        final Level level = entity.level();
        final AABB around = entity.getBoundingBox().inflate(0.0625).expandTowards(0.0, -0.55, 0.0);

        for (final SubLevel subLevel : Sable.HELPER.getAllIntersecting(level, new BoundingBox3d(around))) {
            final BoundingBox3d inPlot = new BoundingBox3d(around);
            inPlot.transformInverse(subLevel.logicalPose());

            if (!level.getBlockStates(inPlot.toMojang()).allMatch(BlockBehaviour.BlockStateBase::isAir)) {
                return false;
            }
        }

        return true;
    }

}
