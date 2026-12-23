package dev.simulated_team.simulated.mixin.accessor;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ScrollValueBehaviour.class)
public interface ScrollValueBehaviourAccessor {

    @Accessor("slotPositioning")
    void simulated$setSlotPositioning(ValueBoxTransform slotPositioning);
}
