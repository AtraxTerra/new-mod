package dev.ryanhcode.sable.mixin.stop_rain;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.mixinhelpers.stop_rain.SubLevelRainHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getHeightmapPos(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos sable$stopSplashParticles(final ClientLevel instance, final Heightmap.Types types, final BlockPos blockPos, final Operation<BlockPos> original) {
        final int height = original.call(instance, types, blockPos).getY();
        return new BlockPos(blockPos.getX(), Math.max(height, SubLevelRainHelper.getSubLevelHeight(instance, blockPos.getX(), 2, blockPos.getZ())), blockPos.getZ());
    }
}
