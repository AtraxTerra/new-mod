package dev.simulated_team.simulated.mixin.accessor;

import com.zurrtum.create.client.content.redstone.link.LinkBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LinkBehaviour.class)
public interface LinkBehaviourAccessor {

    @Accessor("firstSlot")
    void simulated$setFirstSlot(ValueBoxTransform slot);

    @Accessor("secondSlot")
    void simulated$setSecondSlot(ValueBoxTransform slot);
}
