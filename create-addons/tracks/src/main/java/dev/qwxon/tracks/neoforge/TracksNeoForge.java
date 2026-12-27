package dev.qwxon.tracks.neoforge;

import dev.qwxon.tracks.Tracks;
import dev.qwxon.tracks.config.TracksServerConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Tracks.MOD_ID)
public class TracksNeoForge {
    public TracksNeoForge(final IEventBus modBus, final ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, TracksServerConfig.SPEC);
        Tracks.init();
        Tracks.getRegistrate().registerEventListeners(modBus);
    }
}
