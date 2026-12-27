package com.hlysine.create_connected.client;

import com.hlysine.create_connected.ClientHandle;
import com.hlysine.create_connected.ConnectedLang;
import com.hlysine.create_connected.client.contraption.ContraptionMusicManager;
import com.hlysine.create_connected.client.gui.SequencedPulseGeneratorScreen;
import com.hlysine.create_connected.content.contraption.jukebox.PlayContraptionJukeboxPacket;
import com.hlysine.create_connected.content.kineticbridge.KineticBridgeBlock;
import com.hlysine.create_connected.content.sequencedpulsegenerator.SequencedPulseGeneratorBlockEntity;
import com.zurrtum.create.catnip.data.Pair;
import com.zurrtum.create.client.catnip.gui.ScreenOpener;
import com.zurrtum.create.client.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

final class ClientHandleImpl extends ClientHandle {
    private static final int ERROR_COLOR = 0xFF_ff5d6c;

    @Override
    public @Nullable Player getPlayer() {
        return Minecraft.getInstance().player;
    }

    @Override
    public void playContraptionJukebox(PlayContraptionJukeboxPacket packet) {
        ContraptionMusicManager.handle(packet);
    }

    @Override
    public void openSequencedPulseGenerator(SequencedPulseGeneratorBlockEntity generator) {
        ScreenOpener.open(new SequencedPulseGeneratorScreen(generator));
    }

    @Override
    public void showKineticBridgeBounds(KineticBridgeBlock block, BlockPlaceContext context) {
        if (!(context.getPlayer() instanceof LocalPlayer player))
            return;
        BlockPos pos = context.getClickedPos();
        Direction facing = block.getDirectionForPlacement(context);
        Outliner.getInstance()
                .showAABB(Pair.of("kinetic_bridge", pos), new AABB(pos).expandTowards(facing.getStepX(), facing.getStepY(), facing.getStepZ()))
                .colored(ERROR_COLOR);
        player.sendOverlayMessage(ConnectedLang.translateDirect("kinetic_bridge.not_enough_space").withColor(ERROR_COLOR));
    }
}
