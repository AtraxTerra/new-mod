// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public abstract class MachineSoundInstance extends AbstractTickableSoundInstance {
    private static final int RETRY_TICKS = 20;

    private int silentTicks;

    protected MachineSoundInstance(SoundEvent event, SoundSource source, RandomSource random) {
        super(event, source, random);
    }

    public boolean isLost() {
        if (isStopped())
            return true;
        if (Minecraft.getInstance().getSoundManager().isActive(this)) {
            silentTicks = 0;
            return false;
        }
        return ++silentTicks >= RETRY_TICKS;
    }
}
