package fr.atraxterra.createntm.mixin;

import com.hbm.blocks.bomb.BaseChargeBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A charge which is taken away goes off, unless this says that it is safe. */
@Mixin(value = BaseChargeBlock.class, remap = false)
public interface BaseChargeBlockAccessor {
    @Accessor("SAFE_REMOVAL")
    static ThreadLocal<Boolean> createntm$safe() {
        throw new AssertionError();
    }
}
