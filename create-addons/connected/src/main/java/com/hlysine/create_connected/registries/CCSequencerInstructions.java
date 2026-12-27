package com.hlysine.create_connected.registries;

import com.zurrtum.create.content.kinetics.transmission.sequencer.SequencerInstructions;

/**
 * Instructions this mod adds to the sequenced gearshift. The enum itself is extended by a mixin.
 */
public class CCSequencerInstructions {
    /**
     * Turns until the next redstone pulse.
     */
    public static final SequencerInstructions TURN_AWAIT = SequencerInstructions.valueOf("TURN_AWAIT");
    /**
     * Turns for some time, whatever the speed.
     */
    public static final SequencerInstructions TURN_TIME = SequencerInstructions.valueOf("TURN_TIME");
    /**
     * Goes back to the first instruction.
     */
    public static final SequencerInstructions LOOP = SequencerInstructions.valueOf("LOOP");
}
