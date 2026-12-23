package com.ldtteam.common.compat;

import net.minecraft.world.item.ItemStack;
import java.util.stream.Stream;

/**
 * Custom ingredient which lists stacks with a count or components, instead of plain items.
 */
public interface StackListing
{
    Stream<ItemStack> stacks();
}
