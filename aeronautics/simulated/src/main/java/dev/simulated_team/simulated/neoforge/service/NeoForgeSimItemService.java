package dev.simulated_team.simulated.neoforge.service;

import net.neoforged.neoforge.server.ServerLifecycleHooks;
import com.zurrtum.create.AllItemTags;
import dev.simulated_team.simulated.service.SimItemService;
import dev.ryanhcode.sable.util.SableDistUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.FuelValues;

public class NeoForgeSimItemService implements SimItemService {

    public int getBurnTime(final ItemStack stack) {
        final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        // the client of a dedicated server has no server, its values come from the connection
        final FuelValues fuelValues = server != null ? server.fuelValues() : SableDistUtil.getClientLevel().fuelValues();
        return stack.getBurnTime(RecipeType.SMELTING, fuelValues);
    }

    @Override
    public int getSuperheatedBurnTime(final ItemStack stack) {
        // the fuel tags of Create Fly carry no time, this is what a blaze cake gives a blaze burner
        return stack.is(AllItemTags.BLAZE_BURNER_FUEL_SPECIAL) ? 3200 : 0;
    }
}