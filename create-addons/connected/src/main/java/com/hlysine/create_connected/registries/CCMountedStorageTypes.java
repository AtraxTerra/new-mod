package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.fluidvessel.FluidVesselMountedStorageType;
import com.hlysine.create_connected.content.itemsilo.ItemSiloMountedStorageType;
import com.hlysine.create_connected.registrate.RegistryEntry;
import com.zurrtum.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.zurrtum.create.api.contraption.storage.item.MountedItemStorageType;
import com.zurrtum.create.api.registry.CreateRegistryKeys;

public class CCMountedStorageTypes {

    public static final RegistryEntry<MountedItemStorageType<?>, ItemSiloMountedStorageType> SILO =
            CreateConnected.getRegistrate().simple("silo", CreateRegistryKeys.MOUNTED_ITEM_STORAGE_TYPE, ItemSiloMountedStorageType::new);
    public static final RegistryEntry<MountedFluidStorageType<?>, FluidVesselMountedStorageType> FLUID_VESSEL =
            CreateConnected.getRegistrate().simple("fluid_vessel", CreateRegistryKeys.MOUNTED_FLUID_STORAGE_TYPE, FluidVesselMountedStorageType::new);

    public static void register() {
    }
}
