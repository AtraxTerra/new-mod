package com.hlysine.create_connected;

import com.hlysine.create_connected.content.contraption.jukebox.PlayContraptionJukeboxPacket;
import com.hlysine.create_connected.content.kineticbridge.KineticBridgeBlock;
import com.hlysine.create_connected.content.sequencedpulsegenerator.SequencedPulseGeneratorBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.jetbrains.annotations.Nullable;

/**
 * What the common code asks of the client. Nothing happens on a dedicated server, where the client classes don't exist.
 */
public class ClientHandle {
    public static ClientHandle INSTANCE = new ClientHandle();

    /**
     * The one who plays on this computer.
     */
    public @Nullable Player getPlayer() {
        return null;
    }

    public void playContraptionJukebox(PlayContraptionJukeboxPacket packet) {
    }

    public void openSequencedPulseGenerator(SequencedPulseGeneratorBlockEntity generator) {
    }

    public void showKineticBridgeBounds(KineticBridgeBlock block, BlockPlaceContext context) {
    }
}
