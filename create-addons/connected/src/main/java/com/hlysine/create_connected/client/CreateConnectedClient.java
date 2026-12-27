package com.hlysine.create_connected.client;

import com.hlysine.create_connected.ClientHandle;
import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.client.ponder.CCPonderPlugin;
import com.hlysine.create_connected.compat.Mods;
import com.hlysine.create_connected.registries.CCBlocks;
import com.hlysine.create_connected.registries.CCDisplaySources;
import com.zurrtum.create.client.AllDisplaySourceRenders;
import com.zurrtum.create.client.AllItemTooltips;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.List;

@Mod(value = CreateConnected.MODID, dist = Dist.CLIENT)
public class CreateConnectedClient {

    public CreateConnectedClient(IEventBus modEventBus, ModContainer container) {
        ClientHandle.INSTANCE = new ClientHandleImpl();
        CCPartialModels.register();
        PonderIndex.addPlugin(new CCPonderPlugin());
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.addListener(CreateConnectedClient::registerRenderers);
        modEventBus.addListener(CreateConnectedClient::registerTints);
        modEventBus.addListener(CreateConnectedClient::registerItemProperties);
        modEventBus.addListener(CreateConnectedClient::clientSetup);
    }

    /**
     * The game is being built, Create is ready and no resource is loaded yet.
     */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        CCBlockEntityRenderers.register();
        CCBlockEntityBehaviours.register();
        CCBlockModels.register();
        Mods.SIMULATED.executeIfInstalled(() -> SimCompatClient::register);
    }

    private static void registerTints(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.water()), CCBlocks.FAN_SPLASHING_CATALYST.get());
    }

    private static void registerItemProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(CreateConnected.asResource("kinetic_battery_level"), KineticBatteryLevel.CODEC);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CreateConnected.getRegistrate().getAll(Registries.ITEM).forEach(item -> AllItemTooltips.register(item.get()));
            AllDisplaySourceRenders.register(CCDisplaySources.KINETIC_BATTERY.get(), KineticBatteryDisplaySourceRender::new);
        });
    }
}
