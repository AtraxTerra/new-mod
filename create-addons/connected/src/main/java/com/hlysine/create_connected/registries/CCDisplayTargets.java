package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.dashboard.DashboardDisplayTarget;
import com.hlysine.create_connected.registrate.RegistryEntry;
import com.zurrtum.create.api.behaviour.display.DisplayTarget;
import com.zurrtum.create.api.registry.CreateRegistryKeys;

public class CCDisplayTargets {

    public static final RegistryEntry<DisplayTarget, DashboardDisplayTarget> DASHBOARD =
            CreateConnected.getRegistrate().simple("dashboard", CreateRegistryKeys.DISPLAY_TARGET, DashboardDisplayTarget::new);

    public static void register() {
    }
}
