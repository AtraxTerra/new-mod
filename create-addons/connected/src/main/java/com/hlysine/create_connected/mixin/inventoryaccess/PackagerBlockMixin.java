package com.hlysine.create_connected.mixin.inventoryaccess;

import com.hlysine.create_connected.content.inventoryaccessport.PortableInterfaces;
import com.zurrtum.create.content.logistics.packager.PackagerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PackagerBlock.class)
public class PackagerBlockMixin {
    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true)
    private void rejectInventoryAccessBlocks(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        BlockState state = cir.getReturnValue();
        Player player = context.getPlayer();
        if (state == null || player == null || player instanceof FakePlayer)
            return;
        BlockPos targetPos = context.getClickedPos().relative(state.getValue(PackagerBlock.FACING).getOpposite());
        if (PortableInterfaces.isBehind(context.getLevel().getBlockEntity(targetPos))) {
            player.sendOverlayMessage(Component.translatable("create.packager.no_portable_storage"));
            cir.setReturnValue(null);
        }
    }
}
