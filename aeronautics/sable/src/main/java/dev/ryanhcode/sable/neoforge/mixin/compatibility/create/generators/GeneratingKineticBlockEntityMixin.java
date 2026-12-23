package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.generators;

import com.zurrtum.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The speed of every kinetic block is cleared when it is moved to or from a sub-level. Most generators start again by
 * themselves when they are initialized, but not those which wait for their engine to send a different speed
 * (the shaft of the huge engine of Diesel Generators).
 */
@Mixin(GeneratingKineticBlockEntity.class)
public abstract class GeneratingKineticBlockEntityMixin extends KineticBlockEntity {

    @Shadow
    public boolean reActivateSource;

    public GeneratingKineticBlockEntityMixin(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void initialize() {
        super.initialize();

        if (!this.level.isClientSide() && !this.hasSource() && this.speed == 0 && this.getGeneratedSpeed() != 0) {
            this.reActivateSource = true;
        }
    }
}
