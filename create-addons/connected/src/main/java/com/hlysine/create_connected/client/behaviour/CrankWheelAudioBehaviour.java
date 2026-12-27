package com.hlysine.create_connected.client.behaviour;

import com.hlysine.create_connected.content.crankwheel.CrankWheelBlockEntity;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;

/**
 * The sound of a hand crank, which Create only plays for its own block.
 */
public class CrankWheelAudioBehaviour extends KineticAudioBehaviour<CrankWheelBlockEntity> {
    public CrankWheelAudioBehaviour(CrankWheelBlockEntity be) {
        super(be);
    }

    @Override
    public void tickAudio() {
        super.tickAudio();
        int inUse = blockEntity.inUse;
        if (inUse > 0 && AnimationTickHolder.getTicks() % 10 == 0)
            AllSoundEvents.CRANKING.playAt(blockEntity.getLevel(), blockEntity.getBlockPos(), inUse / 2.5f, .65f + (10 - inUse) / 10f, true);
    }
}
