package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.packets;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.AllHandle;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorPackage;
import com.zurrtum.create.content.trains.track.TrackBlockEntity;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes the distance checks of the packet handlers of Create take sub-levels into account
 */
@Mixin(AllHandle.class)
public class AllHandleMixin {

    @WrapOperation(method = "onBlockEntityConfiguration", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerThan(Lnet/minecraft/core/Vec3i;D)Z"))
    private static boolean sable$configurationDistance(final BlockPos instance, final Vec3i playerPos, final double distance, final Operation<Boolean> original, @Local(argsOnly = true) final ServerGamePacketListenerImpl listener) {
        if (Sable.HELPER.getContaining(listener.player.level(), instance) == null) {
            return original.call(instance, playerPos, distance);
        }

        return Sable.HELPER.distanceSquaredWithSubLevels(listener.player.level(), listener.player.position(), Vec3.atCenterOf(instance)) < distance * distance;
    }

    @WrapOperation(method = "lambda$onCurvedTrackDestroy*", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/trains/track/TrackBlockEntity;getBlockPos()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos sable$trackPos(final TrackBlockEntity instance, final Operation<BlockPos> original) {
        return BlockPos.containing(Sable.HELPER.projectOutOfSubLevel(instance.getLevel(), Vec3.atCenterOf(original.call(instance))));
    }

    @WrapOperation(method = "onSuperGlueRemoval", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"))
    private static double sable$glueDistance(final ServerPlayer instance, final Vec3 pos, final Operation<Double> original) {
        return Sable.HELPER.distanceSquaredWithSubLevels(instance.level(), instance.position(), pos);
    }

    @WrapOperation(method = "onPackagePortPlacement", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;closerThan(Lnet/minecraft/core/Position;D)Z"))
    private static boolean sable$portDistance(final Vec3 instance, final Position position, final double distance, final Operation<Boolean> original, @Local(argsOnly = true) final ServerGamePacketListenerImpl listener) {
        return Sable.HELPER.distanceSquaredWithSubLevels(listener.player.level(), instance, position.x(), position.y(), position.z()) < distance * distance;
    }

    @WrapOperation(method = "lambda$onChainPackageInteraction*", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;addLoopingPackage(Lcom/zurrtum/create/content/kinetics/chainConveyor/ChainConveyorPackage;)Z"))
    private static boolean sable$loopingWorldPosition(final ChainConveyorBlockEntity instance, final ChainConveyorPackage chainPackage, final Operation<Boolean> original) {
        chainPackage.worldPosition = instance.getPackagePosition(chainPackage.chainPosition, null);
        return original.call(instance, chainPackage);
    }

    @WrapOperation(method = "lambda$onChainPackageInteraction*", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;addTravellingPackage(Lcom/zurrtum/create/content/kinetics/chainConveyor/ChainConveyorPackage;Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean sable$travellingWorldPosition(final ChainConveyorBlockEntity instance, final ChainConveyorPackage chainPackage, final BlockPos connection, final Operation<Boolean> original) {
        chainPackage.worldPosition = instance.getPackagePosition(chainPackage.chainPosition, connection);
        return original.call(instance, chainPackage, connection);
    }
}
