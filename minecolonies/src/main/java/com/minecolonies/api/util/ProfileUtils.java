package com.minecolonies.api.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * Lookup of player profiles in the user cache of the server.
 */
public final class ProfileUtils
{
    private ProfileUtils()
    {
    }

    public static Optional<GameProfile> getProfile(@NotNull final MinecraftServer server, @NotNull final UUID id)
    {
        return server.services().nameToIdCache().get(id).map(ProfileUtils::toProfile);
    }

    public static Optional<GameProfile> getProfile(@NotNull final MinecraftServer server, @NotNull final String name)
    {
        return server.services().nameToIdCache().get(name).map(ProfileUtils::toProfile);
    }

    public static GameProfile toProfile(@NotNull final NameAndId player)
    {
        return new GameProfile(player.id(), player.name());
    }
}
