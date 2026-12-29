package fr.atraxterra.createntm.mixin;

import com.hbm.blocks.bomb.LandmineBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The same as {@link BaseChargeBlockAccessor} for a mine. */
@Mixin(value = LandmineBlock.class, remap = false)
public interface LandmineBlockAccessor {
    @Accessor("SAFE_REMOVAL")
    static ThreadLocal<Boolean> createntm$safe() {
        throw new AssertionError();
    }
}
