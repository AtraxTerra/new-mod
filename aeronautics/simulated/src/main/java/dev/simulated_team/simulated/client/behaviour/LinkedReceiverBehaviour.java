package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.client.content.redstone.link.LinkBehaviour;
import dev.simulated_team.simulated.content.blocks.redstone.AbstractLinkedReceiverBlockEntity;
import dev.simulated_team.simulated.mixin.accessor.LinkBehaviourAccessor;

public class LinkedReceiverBehaviour extends LinkBehaviour {

    public LinkedReceiverBehaviour(final AbstractLinkedReceiverBlockEntity be) {
        super(be);
        ((LinkBehaviourAccessor) this).simulated$setFirstSlot(new LinkedReceiverFrequencySlot(true));
        ((LinkBehaviourAccessor) this).simulated$setSecondSlot(new LinkedReceiverFrequencySlot(false));
    }
}
