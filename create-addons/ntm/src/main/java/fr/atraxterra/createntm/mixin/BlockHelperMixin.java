package fr.atraxterra.createntm.mixin;

import com.zurrtum.create.foundation.utility.BlockHelper;
import fr.atraxterra.createntm.engine.RigidMachines;
import fr.atraxterra.createntm.mining.DeepVeins;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(BlockHelper.class)
public abstract class BlockHelperMixin {
    /** Whatever machine comes to break a vein of the bedrock only draws from it: a contraption, a borehead, a deployer. */
    @Inject(method = "destroyBlockAs", at = @At("HEAD"), cancellable = true)
    private static void createntm$drawVein(
        Level world, BlockPos pos, @Nullable Player player, ItemStack tool, float effectChance, Consumer<ItemStack> callback, CallbackInfo ci
    ) {
        if (DeepVeins.is(world.getBlockState(pos))) {
            ci.cancel();
            if (world instanceof ServerLevel level && player == null) {
                ItemStack drawn = DeepVeins.draw(level, pos);
                DeepVeins.burst(level, pos);
                if (!drawn.isEmpty()) {
                    callback.accept(drawn);
                }
            }
        }
    }

    /** The schematicannon, a deployer or a player in creative puts down a block of a plan. */
    @Inject(method = "placeSchematicBlock", at = @At("TAIL"))
    private static void createntm$fillMachine(
        Level world, BlockState state, BlockPos target, @Nullable ItemStack stack, @Nullable CompoundTag data, CallbackInfo ci
    ) {
        RigidMachines.built(world, target);
    }
}
