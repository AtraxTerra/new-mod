package fr.atraxterra.copycats.item;

import fr.atraxterra.copycats.block.CopycatBoardBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.function.BiPredicate;

/**
 * Places several boards at once.
 *
 * <p>Based on the copycat box and the copycat catwalk of Create: Connected by Lysine (AGPL-3.0)
 */
public class BoardStructureItem extends BlockItem {
    private final BiPredicate<Direction, Direction> boards;

    /**
     * @param boards whether there is a board on a side, from this side and from where the player looks
     */
    public BoardStructureItem(final Block board, final Properties properties, final BiPredicate<Direction, Direction> boards) {
        super(board, properties);
        this.boards = boards;
    }

    /**
     * The item of the block is the one of a single board
     */
    @Override
    public void registerBlocks(final Map<Block, Item> map, final Item item) {
    }

    @Override
    protected @Nullable BlockState getPlacementState(final BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);

        if (state == null) {
            return null;
        }

        for (final Direction side : Direction.values()) {
            state = state.setValue(CopycatBoardBlock.SIDES.get(side), this.boards.test(side, context.getHorizontalDirection()));
        }

        return this.canPlace(context, state) ? state : null;
    }
}
