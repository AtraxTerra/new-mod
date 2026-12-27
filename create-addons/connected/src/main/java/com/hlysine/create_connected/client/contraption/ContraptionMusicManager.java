package com.hlysine.create_connected.client.contraption;

import com.hlysine.create_connected.content.contraption.jukebox.PlayContraptionJukeboxPacket;
import com.zurrtum.create.catnip.data.Pair;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Plays the records of jukeboxes on contraptions, which the game only does for the ones in the world.
 */
public class ContraptionMusicManager {
    private static final Map<Pair<Integer, BlockPos>, SoundInstance> playingContraptionRecords = new HashMap<>();

    public static void handle(PlayContraptionJukeboxPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().identifier().equals(packet.level()))
            return;
        if (!level.isLoaded(packet.worldPos()))
            return;
        if (!(level.getEntity(packet.contraptionId()) instanceof AbstractContraptionEntity contraption))
            return;

        JukeboxSong song = null;
        if (packet.play()) {
            Optional<Holder.Reference<JukeboxSong>> holder = level.registryAccess()
                    .lookupOrThrow(Registries.JUKEBOX_SONG)
                    .get(packet.recordId());
            if (holder.isEmpty())
                return;
            song = holder.get().value();
        }
        playContraptionMusic(level, song, contraption, packet.contraptionPos(), packet.worldPos(), packet.silent());
    }

    private static void playContraptionMusic(ClientLevel level,
                                             @Nullable JukeboxSong song,
                                             AbstractContraptionEntity entity,
                                             BlockPos localPos,
                                             BlockPos worldPos,
                                             boolean silent) {
        Minecraft minecraft = Minecraft.getInstance();
        Pair<Integer, BlockPos> contraption = Pair.of(entity.getId(), localPos);
        SoundInstance previous = playingContraptionRecords.remove(contraption);
        if (previous != null)
            minecraft.getSoundManager().stop(previous);

        if (song != null) {
            if (!silent)
                minecraft.gui.hud.setNowPlaying(song.description());

            SoundInstance newInstance = new ContraptionRecordSoundInstance(song.soundEvent().value(), entity, localPos);
            playingContraptionRecords.put(contraption, newInstance);
            minecraft.getSoundManager().play(newInstance);
        }

        for (LivingEntity listener : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPos).inflate(3.0)))
            listener.setRecordPlayingNearby(worldPos, song != null);
    }
}
