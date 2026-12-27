package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryInteractionPoint;
import com.hlysine.create_connected.registrate.RegistryEntry;
import com.zurrtum.create.api.registry.CreateRegistryKeys;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

public class CCArmInteractionPointTypes {

    public static final RegistryEntry<ArmInteractionPointType, KineticBatteryInteractionPoint.Type> KINETIC_BATTERY =
            CreateConnected.getRegistrate().simple("kinetic_battery", CreateRegistryKeys.ARM_INTERACTION_POINT_TYPE, KineticBatteryInteractionPoint.Type::new);

    public static void register() {
    }
}
