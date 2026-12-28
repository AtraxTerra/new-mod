package fr.atraxterra.createntm.mixin;

import com.zurrtum.create.foundation.utility.BlockHelper;
import fr.atraxterra.createntm.engine.RigidMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The schematicannon, a deployer or a player in creative puts down a block of a plan. */
@Mixin(BlockHelper.class)
public abstract class BlockHelperMixin {
    @Inject(method = "placeSchematicBlock", at = @At("TAIL"))
    private static void createntm$fillMachine(
        Level world, BlockState state, BlockPos target, @Nullable ItemStack stack, @Nullable CompoundTag data, CallbackInfo ci
    ) {
        RigidMachines.built(world, target);
    }
}
