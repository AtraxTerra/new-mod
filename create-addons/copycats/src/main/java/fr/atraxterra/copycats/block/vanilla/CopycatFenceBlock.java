package fr.atraxterra.copycats.block.vanilla;

import com.zurrtum.create.content.decoration.copycat.CopycatBlock;
import fr.atraxterra.copycats.block.Copycat;
import fr.atraxterra.copycats.block.CopycatLogic;
import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometries;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Pieces;
import fr.atraxterra.copycats.geometry.Turn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A fence which connects to all others. The pieces it is cut into come from Create: Connected by Lysine (AGPL-3.0)
 */
public class CopycatFenceBlock extends FenceBlock implements Copycat {
    private final Geometries geometries = new Geometries(state -> {
        final Map<Direction, Boolean> connected = new EnumMap<>(Direction.class);
        final List<Box> boxes = new ArrayList<>(List.of(new Box(6, 0, 6, 10, 16, 10)));

        for (final Direction side : Direction.Plane.HORIZONTAL) {
            connected.put(side, state.getValue(PROPERTY_BY_DIRECTION.get(side)));

            if (connected.get(side)) {
                final Turn turn = Turn.facing(side, false);
                boxes.add(turn.apply(new Box(7, 6, 10, 9, 9, 16)));
                boxes.add(turn.apply(new Box(7, 12, 10, 9, 15, 16)));
            }
        }

        return Geometry.of(new Part(0, Pieces.fence(connected), boxes));
    });

    public CopycatFenceBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(CopycatBlock.EMISSIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CopycatBlock.EMISSIVE);
    }

    @Override
    public boolean connectsTo(final BlockState state, final boolean faceSolid, final Direction direction) {
        return state.is(BlockTags.FENCES) || super.connectsTo(state, faceSolid, direction);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
        final InteractionResult result = CopycatLogic.useWithoutItem(this, state, level, pos, player, hit);
        return result == InteractionResult.PASS ? super.useWithoutItem(state, level, pos, player, hit) : result;
    }

    @Override
    public Geometry geometry(final BlockState state) {
        return this.geometries.of(state);
    }

    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hit) {
        return CopycatLogic.useItemOn(this, stack, state, level, pos, player, hand, hit);
    }

    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity placer, final ItemStack stack) {
        CopycatLogic.setPlacedBy(level, pos, state, placer);
    }

    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        CopycatLogic.playerWillDestroy(level, pos, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double distance) {
        CopycatLogic.fallOn(level, pos, entity, distance);
    }

    @Override
    protected float getDestroyProgress(final BlockState state, final Player player, final BlockGetter level, final BlockPos pos) {
        return CopycatLogic.destroyProgress(state, player, level, pos);
    }
}
