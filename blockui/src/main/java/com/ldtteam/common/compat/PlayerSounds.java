package com.ldtteam.common.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/**
 * Sounds which only a single player hears.
 */
public final class PlayerSounds
{
    private PlayerSounds()
    {
    }

    public static void play(final Player player, final SoundEvent sound, final SoundSource source, final float volume, final float pitch)
    {
        if (player instanceof final ServerPlayer serverPlayer)
        {
            serverPlayer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                source,
                player.getX(),
                player.getY(),
                player.getZ(),
                volume,
                pitch,
                player.getRandom().nextLong()));
        }
        else
        {
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), sound, source, volume, pitch, false);
        }
    }
}
