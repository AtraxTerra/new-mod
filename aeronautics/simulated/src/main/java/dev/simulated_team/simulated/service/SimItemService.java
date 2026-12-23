package dev.simulated_team.simulated.service;

import org.jetbrains.annotations.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

public interface SimItemService {

    SimItemService INSTANCE = ServiceUtil.load(SimItemService.class);

    @Nullable
    static DyeColor getDyeColor(final ItemStack itemStack) {
        return itemStack.get(DataComponents.DYE);
    }

    int getBurnTime(final ItemStack stack);

    int getSuperheatedBurnTime(final ItemStack stack);
}
