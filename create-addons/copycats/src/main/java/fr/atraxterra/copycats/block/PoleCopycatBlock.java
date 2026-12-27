package fr.atraxterra.copycats.block;

import com.zurrtum.create.catnip.placement.IPlacementHelper;
import com.zurrtum.create.catnip.placement.PlacementHelpers;
import com.zurrtum.create.foundation.placement.PoleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A long and thin copycat: a click with the same block makes it longer.
 *
 * <p>Based on the copycat beam and the vertical copycat step of Create: Connected by Lysine (AGPL-3.0)
 */
public abstract class PoleCopycatBlock extends ShapedCopycatBlock {
    private final int placementHelper;

    protected <T extends Comparable<T>> PoleCopycatBlock(final Properties properties, final Property<T> orientation, final Function<BlockState, Axis> axis) {
        super(properties);
        this.placementHelper = PlacementHelpers.register(new PoleHelper<T>(state -> state.is(this), axis, orientation) {
            @Override
            public Predicate<ItemStack> getItemPredicate() {
                return stack -> stack.is(PoleCopycatBlock.this.asItem());
            }
        });
    }

    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hit) {
        if (player != null && !player.isShiftKeyDown() && player.mayBuild()) {
            final IPlacementHelper helper = PlacementHelpers.get(this.placementHelper);

            if (helper.matchesItem(stack)) {
                return helper.getOffset(player, level, state, pos, hit).placeInWorld(level, (BlockItem) stack.getItem(), player, hand);
            }
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
}
