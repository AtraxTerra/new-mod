package com.minecolonies.api.items;

import com.minecolonies.api.items.component.ModDataComponents;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.ItemStack;
import com.minecolonies.api.blocks.AbstractBlockHut;
import net.minecraft.world.item.BlockItem;

/**
 * A custom item class for hut blocks.
 */
public class ItemBlockHut extends BlockItem
{
    /**
     * This items block.
     */
    private AbstractBlockHut<?> block;

    /**
     * Creates a new ItemBlockHut representing the item form of the given {@link AbstractBlockHut}.
     * 
     * @param block   the {@link AbstractBlockHut} this item represents.
     * @param builder the item properties to use.
     */
    public ItemBlockHut(AbstractBlockHut<?> block, Properties builder)
    {
        super(block, builder);
        this.block = block;
    }

    @Override
    public void appendHoverText(
        final ItemStack stack,
        final TooltipContext context,
        final TooltipDisplay display,
        final Consumer<Component> tooltip,
        final TooltipFlag flags)
    {
        super.appendHoverText(stack, context, display, tooltip, flags);

        stack.addToTooltip(ModDataComponents.HUT_COMPONENT, context, display, tooltip, flags);
        stack.addToTooltip(ModDataComponents.COLONY_ID_COMPONENT, context, display, tooltip, flags);
    }
}
