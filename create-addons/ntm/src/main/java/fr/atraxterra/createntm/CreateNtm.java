package fr.atraxterra.createntm;

import fr.atraxterra.createntm.diesel.DieselBridge;
import fr.atraxterra.createntm.engine.RigidMachines;
import fr.atraxterra.createntm.hazard.CarriedItems;
import fr.atraxterra.createntm.network.Networks;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(CreateNtm.ID)
public final class CreateNtm {
    public static final String ID = "create_ntm";

    public CreateNtm(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, NtmConfig.SPEC);
        NtmRegistry.register(bus);
        if (ModList.get().isLoaded("createdieselgenerators")) {
            DieselBridge.register(bus);
        }
        bus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
            RigidMachines.register();
            CarriedItems.register();
            Networks.register();
            NtmRegistry.setUp();
        }));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
