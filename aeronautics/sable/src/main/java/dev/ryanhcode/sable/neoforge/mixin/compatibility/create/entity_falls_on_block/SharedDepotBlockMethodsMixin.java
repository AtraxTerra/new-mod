package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.entity_falls_on_block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.content.logistics.depot.SharedDepotBlockMethods;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Entities on a sub-level are outside of its plot, so the depot is looked for where they stand
 */
@Mixin(SharedDepotBlockMethods.class)
public class SharedDepotBlockMethodsMixin {

    @WrapOperation(method = "onLanded", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos sable$blockPosition(final Entity instance, final Operation<BlockPos> original) {
        final BlockPos onPos = instance.getOnPos();
        return Sable.HELPER.getContaining(instance.level(), onPos) != null ? onPos : original.call(instance);
    }

    @WrapOperation(method = "onLanded", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/logistics/box/PackageEntity;centerPackage(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)Z"))
    private static boolean sable$centerPackage(final Entity entity, final Vec3 target, final Operation<Boolean> original) {
        return original.call(entity, Sable.HELPER.projectOutOfSubLevel(entity.level(), target));
    }
}
