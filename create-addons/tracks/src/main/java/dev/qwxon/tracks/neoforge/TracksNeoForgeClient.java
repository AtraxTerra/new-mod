package dev.qwxon.tracks.neoforge;

import dev.qwxon.tracks.Tracks;
import dev.qwxon.tracks.TracksClient;
import dev.qwxon.tracks.content.blocks.wheel_mount.AdjustableWheelMountRenderer;
import dev.ryanhcode.offroad.index.OffroadBlockEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Tracks.MOD_ID, dist = Dist.CLIENT)
public class TracksNeoForgeClient {
    public TracksNeoForgeClient(final IEventBus modBus, final ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(TracksClient::setup));
        // after Offroad, whose renderer it replaces
        modBus.addListener(EventPriority.LOW, (EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(OffroadBlockEntityTypes.WHEEL_MOUNT.get(), AdjustableWheelMountRenderer::new));
        TracksClient.init();
    }
}
