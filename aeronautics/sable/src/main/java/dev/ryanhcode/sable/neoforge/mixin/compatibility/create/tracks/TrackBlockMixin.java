package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.tracks;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.trains.track.TrackBlock;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TrackBlock.class)
public class TrackBlockMixin implements BlockSubLevelAssemblyListener {

    @Redirect(method = "getStateForPlacement", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getLookAngle()Lnet/minecraft/world/phys/Vec3;"))
    public Vec3 sable$getLookAngle(final Player instance, @Local(argsOnly = true) final BlockPlaceContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final SubLevel subLevel = Sable.HELPER.getContaining(level, clickedPos);

        Vec3 lookAngle = instance.getLookAngle();

        if (subLevel != null) {
            lookAngle = subLevel.logicalPose().transformNormalInverse(lookAngle);
        }

        return lookAngle;
    }

    @Override
    public void afterMove(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos) {
    }

    /**
     * Rails enter the railway network when they are placed, which an assembly skips: without this no station, signal or
     * train would work on them.
     */
    @Override
    public void afterAllMoved(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos, final SubLevelAssemblyHelper.AssemblyTransform transform) {
        resultingLevel.scheduleTick(newPos, newState.getBlock(), 1);
    }

}
