package dev.qwxon.tracks.content.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/**
 * Placed on the ground, a mount leaves the room its wheel needs under it
 */
public class TrackMountBlockItem extends BlockItem {
    public TrackMountBlockItem(final Block block, final Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(final UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) {
            return super.useOn(context);
        }
        final BlockPos raised = context.getClickedPos().above(2);
        return this.place(BlockPlaceContext.at(new BlockPlaceContext(context), raised, Direction.UP));
    }
}
