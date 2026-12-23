package dev.simulated_team.simulated.mixin.accessor;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SmartBlockEntity.class)
public interface SmartBlockEntityAccessor {

    @Invoker
    void invokeSaveAdditional(ValueOutput output);
}
