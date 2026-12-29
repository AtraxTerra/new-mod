// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.content.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public class FurnaceBurnItem extends Item {
    int burnTime;
    public FurnaceBurnItem(Properties properties, int burnTime) {
        super(properties);
        this.burnTime = burnTime;
    }
    public int getBurnTime() {
        return burnTime;
    }
}
