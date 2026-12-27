package fr.atraxterra.copycats.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fr.atraxterra.copycats.block.vanilla.CopycatFenceBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Wooden and other fences do not connect to each other, but a copycat can look like any of them
 */
@Mixin(FenceBlock.class)
public abstract class FenceBlockMixin {
    @ModifyReturnValue(method = "isSameFence", at = @At("RETURN"))
    private boolean copycats$connectToCopycat(final boolean same, final BlockState other) {
        return same || other.getBlock() instanceof CopycatFenceBlock;
    }
}
