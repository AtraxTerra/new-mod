package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryDisplaySource;
import com.hlysine.create_connected.registrate.RegistryEntry;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.registry.CreateRegistryKeys;
import com.zurrtum.create.content.redstone.displayLink.source.BoilerDisplaySource;

import java.util.function.Supplier;

public class CCDisplaySources {

    public static final RegistryEntry<DisplaySource, BoilerDisplaySource> BOILER_STATUS = simple("boiler_status", BoilerDisplaySource::new);
    public static final RegistryEntry<DisplaySource, KineticBatteryDisplaySource> KINETIC_BATTERY = simple("kinetic_battery", KineticBatteryDisplaySource::new);

    private static <T extends DisplaySource> RegistryEntry<DisplaySource, T> simple(String name, Supplier<T> supplier) {
        return CreateConnected.getRegistrate().simple(name, CreateRegistryKeys.DISPLAY_SOURCE, supplier);
    }

    public static void register() {
    }
}
