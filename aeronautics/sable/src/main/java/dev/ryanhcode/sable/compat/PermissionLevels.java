package dev.ryanhcode.sable.compat;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.player.Player;

/**
 * Checks of permissions by numeric level (0-4).
 */
public final class PermissionLevels
{
    private PermissionLevels()
    {
    }

    public static boolean has(final CommandSourceStack source, final int level)
    {
        return has(source.permissions(), level);
    }

    public static boolean has(final Player player, final int level)
    {
        return has(player.permissions(), level);
    }

    private static boolean has(final PermissionSet permissions, final int level)
    {
        return level <= 0 || permissions.hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
    }
}
