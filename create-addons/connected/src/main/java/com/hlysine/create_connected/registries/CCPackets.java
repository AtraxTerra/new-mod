package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.content.contraption.jukebox.PlayContraptionJukeboxPacket;
import com.hlysine.create_connected.content.sequencedpulsegenerator.ConfigureSequencedPulseGeneratorPacket;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class CCPackets {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ConfigureSequencedPulseGeneratorPacket.TYPE, ConfigureSequencedPulseGeneratorPacket.STREAM_CODEC,
                ConfigureSequencedPulseGeneratorPacket::handle);
        registrar.playToClient(PlayContraptionJukeboxPacket.TYPE, PlayContraptionJukeboxPacket.STREAM_CODEC,
                PlayContraptionJukeboxPacket::handle);
    }
}
