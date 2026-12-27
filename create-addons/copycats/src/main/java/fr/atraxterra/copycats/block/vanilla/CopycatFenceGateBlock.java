package fr.atraxterra.copycats.block.vanilla;

import com.zurrtum.create.content.decoration.copycat.CopycatBlock;
import com.zurrtum.create.foundation.block.ProperWaterloggedBlock;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A fence gate, which can stand in water. The pieces it is cut into come from Create: Connected by Lysine (AGPL-3.0)
 */
public class CopycatFenceGateBlock extends FenceGateBlock implements Copycat, ProperWaterloggedBlock {
    private final Geometries geometries = new Geometries(state -> {
        final Turn turn = Turn.facing(state.getValue(FACING), false);
        final int bottom = state.getValue(IN_WALL) ? 2 : 5;
        final List<Box> boxes = new ArrayList<>(List.of(new Box(0, bottom, 7, 2, bottom + 11, 9), new Box(14, bottom, 7, 16, bottom + 11, 9)));

        // two bars, and what connects them
        for (final Box door : state.getValue(OPEN) ? List.of(new Box(0, bottom + 1, 9, 2, bottom + 10, 15), new Box(14, bottom + 1, 9, 16, bottom + 10, 15)) : List.of(new Box(2, bottom + 1, 7, 14, bottom + 10, 9))) {
            boxes.add(door.slab(Direction.DOWN, 3));
            boxes.add(door.slab(Direction.UP, 3));
            boxes.add(state.getValue(OPEN) ? door.slab(Direction.SOUTH, 2) : door.with(Direction.Axis.X, 6, 10));
        }

        return Geometry.of(new Part(0, Pieces.fenceGate(state.getValue(FACING), state.getValue(OPEN), state.getValue(IN_WALL)), boxes.stream().map(turn::apply).toList()));
    });

    public CopycatFenceGateBlock(final Properties properties) {
        super(properties, SoundEvents.COPPER_TRAPDOOR_OPEN, SoundEvents.COPPER_TRAPDOOR_CLOSE);
        this.registerDefaultState(this.defaultBlockState().setValue(CopycatBlock.EMISSIVE, false).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CopycatBlock.EMISSIVE, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.withWater(super.getStateForPlacement(context), context);
    }

    @Override
    protected FluidState getFluidState(final BlockState state) {
        return this.fluidState(state);
    }

    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction side, final BlockPos neighbourPos, final BlockState neighbour, final RandomSource random) {
        this.updateWater(level, ticks, state, pos);
        return super.updateShape(state, level, ticks, pos, side, neighbourPos, neighbour, random);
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
