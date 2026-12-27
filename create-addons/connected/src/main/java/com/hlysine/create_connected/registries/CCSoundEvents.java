package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.registrate.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

/**
 * The music of the two discs.
 */
public class CCSoundEvents {

    public static final RegistryEntry<SoundEvent, SoundEvent> ELEVATOR_MUSIC = create("elevator_music");
    public static final RegistryEntry<SoundEvent, SoundEvent> INTERLUDE_MUSIC = create("interlude_music");

    private static RegistryEntry<SoundEvent, SoundEvent> create(String name) {
        return CreateConnected.getRegistrate().simple(name, Registries.SOUND_EVENT,
                () -> SoundEvent.createVariableRangeEvent(CreateConnected.asResource(name)));
    }

    public static void register() {
    }
}
