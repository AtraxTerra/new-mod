package com.minecolonies.api.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Level and player of the client with common types, so that classes which also exist on dedicated servers do not depend on client classes.
 * May only be called on the client.
 */
public final class ClientAccess
{
    private ClientAccess()
    {
    }

    @Nullable
    public static Level level()
    {
        return Minecraft.getInstance().level;
    }

    @Nullable
    public static Player player()
    {
        return Minecraft.getInstance().player;
    }
}
