package com.hlysine.create_connected.mixin.inventoryaccess;

import com.hlysine.create_connected.content.inventoryaccessport.PortableInterfaces;
import com.zurrtum.create.content.logistics.packager.PackagerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PackagerBlockEntity.class, remap = false)
public class PackagerBlockEntityMixin {
    @Inject(method = "supportsBlockEntity", at = @At("HEAD"), cancellable = true)
    private void supportsInventoryAccess(BlockEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (PortableInterfaces.isBehind(target))
            cir.setReturnValue(false);
    }
}
