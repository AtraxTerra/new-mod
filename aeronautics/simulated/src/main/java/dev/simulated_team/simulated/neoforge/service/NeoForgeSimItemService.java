package dev.simulated_team.simulated.neoforge.service;

import net.neoforged.neoforge.server.ServerLifecycleHooks;
import com.zurrtum.create.AllItemTags;
import dev.simulated_team.simulated.service.SimItemService;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public class NeoForgeSimItemService implements SimItemService {

    public int getBurnTime(final ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING, ServerLifecycleHooks.getCurrentServer().fuelValues());
    }

    @Override
    public int getSuperheatedBurnTime(final ItemStack stack) {
        // the fuel tags of Create Fly carry no time, this is what a blaze cake gives a blaze burner
        return stack.is(AllItemTags.BLAZE_BURNER_FUEL_SPECIAL) ? 3200 : 0;
    }
}