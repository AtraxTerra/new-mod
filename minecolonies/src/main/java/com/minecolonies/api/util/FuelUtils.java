package com.minecolonies.api.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.FuelValues;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

/**
 * Furnace fuel lookup. Fuel values belong to the running world, they aren't static anymore.
 */
public final class FuelUtils
{
    private FuelUtils()
    {
    }

    /**
     * @return true if the stack burns in a furnace. False when no world is loaded.
     */
    public static boolean isFuel(@NotNull final ItemStack stack)
    {
        final FuelValues values;
        if (ServerLifecycleHooks.getCurrentServer() != null)
        {
            values = ServerLifecycleHooks.getCurrentServer().fuelValues();
        }
        else
        {
            values = FMLEnvironment.getDist().isClient() ? ClientAccess.getFuelValues() : null;
        }
        return values != null && values.isFuel(stack);
    }

    /**
     * Keeps client classes away from dedicated servers.
     */
    private static final class ClientAccess
    {
        private static FuelValues getFuelValues()
        {
            return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.fuelValues();
        }
    }
}
